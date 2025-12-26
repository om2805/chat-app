package com.upg.chatapp.controller;
import com.upg.chatapp.entity.ChatMessage;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Controller
public class ChatController {

    @MessageMapping("/sendMessage")
    @SendTo("/topic/messages")
    public ChatMessage sendMessage(ChatMessage chatMessage , SimpMessageHeaderAccessor headerAccessor ) {
        String username = (String) headerAccessor
                .getSessionAttributes()
                .get("username");

        chatMessage.setSender(username);
        chatMessage.setType(ChatMessage.MessageType.CHAT);
        chatMessage.setDateTime(LocalDateTime.now());
        return chatMessage;
    }

    @GetMapping("/chat")
    public String chat() {
        return "chat";
    }
}
