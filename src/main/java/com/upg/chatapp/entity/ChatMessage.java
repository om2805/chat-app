package com.upg.chatapp.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class ChatMessage {
    private Long id;
    private String message;
    private String sender;
    private MessageType type;
    private LocalDateTime dateTime;
    private String room;
    public enum MessageType {
        CHAT,
        JOIN,
        LEAVE,
    }
}
