package com.grapetec.wecom.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.cp.bean.message.WxCpXmlMessage;
import me.chanjar.weixin.cp.bean.message.WxCpXmlOutMessage;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class WecomMessageService {
    
    private final OpenclawService openclawService;
    
    public WxCpXmlOutMessage handleMessage(WxCpXmlMessage inMessage) {
        String userId = inMessage.getFromUserName();
        String content = inMessage.getContent();
        
        if (content == null || content.trim().isEmpty()) {
            return null;
        }
        
        processMessageAsync(userId, content);
        return null;
    }
    
    private void processMessageAsync(String userId, String content) {
        new Thread(() -> {
            try {
                String response = openclawService.sendMessage(userId, content);
                openclawService.sendToWecom(userId, response);
            } catch (Exception e) {
                log.error("处理消息异常: userId={}", userId, e);
            }
        }).start();
    }
}
