package com.upg.chatapp.store;

import com.upg.chatapp.entity.ChatMessage;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatRoomStore {

    private final Map<String, List<ChatMessage>> rooms = new ConcurrentHashMap<>();
    private static final int MAX_MESSAGES = 50;

    public void addMessage(ChatMessage chatMessage) {
        rooms.computeIfAbsent(chatMessage.getRoom(), r -> new ArrayList<>());
        List<ChatMessage> list = rooms.get(chatMessage.getRoom());

        list.add(chatMessage);
        if (list.size() > MAX_MESSAGES) {
            list.remove(0);
        }
    }

    public List<ChatMessage> getMessages(String room) {
        return new ArrayList<>(rooms.getOrDefault(room, List.of()));
    }
}

