package com.upg.chatapp.Listner;

import com.upg.chatapp.entity.ChatMessage;
import com.upg.chatapp.store.ChatRoomStore;
import lombok.AllArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.time.LocalDateTime;
import java.util.List;

@Component
@AllArgsConstructor
public class WebSocketEventListener {

    private final SimpMessagingTemplate simpMessagingTemplate;
    private final ChatRoomStore chatRoomStore;
    @EventListener
    public void handleSubscribe(SessionSubscribeEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String destination = accessor.getDestination();
        String username = (String) accessor.getSessionAttributes().get("username");

        if (destination != null && destination.startsWith("/topic/chat/")) {
            String room = destination.substring("/topic/chat/".length());

            // Store room in session for disconnect handling
            accessor.getSessionAttributes().put("currentRoom", room);

            // Send chat history to the user
            List<ChatMessage> history = chatRoomStore.getMessages(room);
            for (ChatMessage msg : history) {
                simpMessagingTemplate.convertAndSendToUser(
                        accessor.getSessionId(),
                        "/queue/history",
                        msg
                );
            }

            // Send JOIN notification to all users in the room
            ChatMessage joinMsg = new ChatMessage();
            joinMsg.setSender(username);
            joinMsg.setRoom(room);
            joinMsg.setType(ChatMessage.MessageType.JOIN);
            joinMsg.setMessage("joined the room");
            joinMsg.setDateTime(LocalDateTime.now());

           simpMessagingTemplate.convertAndSend(destination, joinMsg);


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
