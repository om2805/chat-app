package com.upg.chatapp.controller;
import com.upg.chatapp.entity.ChatMessage;
import com.upg.chatapp.store.ChatRoomStore;
import lombok.AllArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;
@AllArgsConstructor
@Controller
public class ChatController {
    private SimpMessagingTemplate messagingTemplate;
    private ChatRoomStore chatRoomStore;

    @MessageMapping("/sendMessage")
    public void sendMessage(
            ChatMessage chatMessage,
            SimpMessageHeaderAccessor headerAccessor
    ) {
        String username =
                (String) headerAccessor.getSessionAttributes().get("username");

        chatMessage.setSender(username);
        chatMessage.setType(ChatMessage.MessageType.CHAT);
        chatMessage.setDateTime(LocalDateTime.now());
        chatRoomStore.addMessage(chatMessage);
        messagingTemplate.convertAndSend(
                "/topic/chat/" + chatMessage.getRoom(),
                chatMessage
        );
    }


}
