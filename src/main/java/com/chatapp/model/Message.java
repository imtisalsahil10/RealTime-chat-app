package com.chatapp.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a chat message in the application
 */
public class Message {
    private String id;
    private String sender;
    private String content;
    private String roomId;
    private MessageType type;
    private LocalDateTime timestamp;
    private String recipient; // For private messages
    
    public enum MessageType {
        TEXT,
        JOIN,
        LEAVE,
        PRIVATE,
        SYSTEM,
        EMOJI,
        FILE
    }
    
    public Message() {
        this.timestamp = LocalDateTime.now();
        this.id = generateId();
    }
    
    public Message(String sender, String content, String roomId, MessageType type) {
        this();
        this.sender = sender;
        this.content = content;
        this.roomId = roomId;
        this.type = type;
    }
    
    private String generateId() {
        return System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    
    public MessageType getType() { return type; }
    public void setType(MessageType type) { this.type = type; }
    
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    
    public String getFormattedTimestamp() {
        return timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
    
    public String getFormattedMessage() {
        switch (type) {
            case JOIN:
                return "🟢 " + sender + " joined the chat";
            case LEAVE:
                return "🔴 " + sender + " left the chat";
            case SYSTEM:
                return "ℹ️ " + content;
            case PRIVATE:
                return "🔒 [Private] " + sender + ": " + content;
            default:
                return sender + ": " + content;
        }
    }
    
    @Override
    public String toString() {
        return String.format("[%s] %s: %s", getFormattedTimestamp(), sender, content);
    }
}
