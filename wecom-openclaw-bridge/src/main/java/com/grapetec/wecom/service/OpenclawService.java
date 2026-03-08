package com.grapetec.wecom.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.message.WxCpMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpenclawService {
    
    private final WxCpService wxCpService;
    private final WebClient webClient;
    
    @Value("${openclaw.gateway-url}")
    private String gatewayUrl;
    
    @Value("${openclaw.agent-id:main}")
    private String agentId;
    
    @Value("${wecom.agent-id}")
    private Integer wecomAgentId;
    
    public String sendMessage(String userId, String message) {
        var request = Map.of(
            "model", "openclaw:" + agentId,
            "user", userId,
            "messages", List.of(Map.of("role", "user", "content", message))
        );
        
        var response = webClient.post()
            .uri(gatewayUrl + "/v1/chat/completions")
            .bodyValue(request)
            .retrieve()
            .bodyToMono(Map.class)
            .block();
        
        return extractContent(response);
    }
    
    private String extractContent(Map<String, Object> response) {
        try {
            var choices = (List<Map<String, Object>>) response.get("choices");
            var message = (Map<String, Object>) choices.get(0).get("message");
            return (String) message.get("content");
        } catch (Exception e) {
            log.error("解析响应失败", e);
            return "抱歉，处理消息时出错了";
        }
    }
    
    public void sendToWecom(String userId, String content) {
        try {
            WxCpMessage message = WxCpMessage.TEXT()
                .agentId(wecomAgentId)
                .toUser(userId)
                .content(content)
                .build();
            wxCpService.getMessageService().send(message);
        } catch (Exception e) {
            log.error("发送企业微信消息失败: userId={}", userId, e);
        }
    }
}
    
    public void sendToWecom(String userId, String content) {
        try {
            WxCpMessage message = WxCpMessage.TEXT()
                .agentId(agentId)
                .toUser(userId)
                .content(content)
                .build();
            wxCpService.getMessageService().send(message);
        } catch (Exception e) {
            log.error("发送企业微信消息失败: userId={}", userId, e);
        }
    }
    
    private record ChatRequest(String sessionId, String message) {}
}
