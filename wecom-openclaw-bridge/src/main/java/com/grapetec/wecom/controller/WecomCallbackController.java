package com.grapetec.wecom.controller;

import com.grapetec.wecom.service.WecomMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.message.WxCpXmlMessage;
import me.chanjar.weixin.cp.bean.message.WxCpXmlOutMessage;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/wecom")
@RequiredArgsConstructor
public class WecomCallbackController {
    
    private final WxCpService wxCpService;
    private final WecomMessageService messageService;
    
    @GetMapping("/callback")
    public String verify(@RequestParam("msg_signature") String signature,
                        @RequestParam("timestamp") String timestamp,
                        @RequestParam("nonce") String nonce,
                        @RequestParam("echostr") String echostr) {
        try {
            return wxCpService.checkSignature(signature, timestamp, nonce, echostr);
        } catch (Exception e) {
            log.error("验证失败", e);
            return "error";
        }
    }
    
    @PostMapping("/callback")
    public String handleMessage(@RequestBody String requestBody,
                               @RequestParam("msg_signature") String signature,
                               @RequestParam("timestamp") String timestamp,
                               @RequestParam("nonce") String nonce) {
        try {
            WxCpXmlMessage inMessage = WxCpXmlMessage.fromEncryptedXml(
                requestBody, wxCpService.getWxCpConfigStorage(), timestamp, nonce, signature);
            
            log.info("收到消息: userId={}, content={}", inMessage.getFromUserName(), inMessage.getContent());
            
            WxCpXmlOutMessage outMessage = messageService.handleMessage(inMessage);
            
            if (outMessage != null) {
                return outMessage.toEncryptedXml(wxCpService.getWxCpConfigStorage());
            }
            return "success";
        } catch (Exception e) {
            log.error("处理消息失败", e);
            return "error";
        }
    }
}
