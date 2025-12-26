package com.upg.chatapp.Listner;

import com.upg.chatapp.entity.ChatMessage;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.time.LocalDateTime;

@Component
public class WebSocketEventListener {

    private final SimpMessagingTemplate simpMessagingTemplate;

    public WebSocketEventListener(SimpMessagingTemplate simpMessagingTemplate) {
        this.simpMessagingTemplate = simpMessagingTemplate;
    }

    @EventListener
    public void handleSubscribe(SessionSubscribeEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());

        String username =
                (String) accessor.getSessionAttributes().get("username");

        if (username != null) {
            ChatMessage msg = new ChatMessage();
            msg.setSender(username);
            msg.setType(ChatMessage.MessageType.JOIN);
            msg.setMessage("joined the chat");
            msg.setDateTime(LocalDateTime.now());

            simpMessagingTemplate.convertAndSend("/topic/messages", msg);
        }
    }


    @EventListener
    public void handleWebSocketDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String username =
                (String) accessor.getSessionAttributes().get("username");

        if (username != null) {
            ChatMessage msg = new ChatMessage();
            msg.setSender(username);
            msg.setType(ChatMessage.MessageType.LEAVE);
            msg.setMessage("left the chat");
            msg.setDateTime(LocalDateTime.now());

            simpMessagingTemplate.convertAndSend("/topic/messages", msg);
        }
    }
}
