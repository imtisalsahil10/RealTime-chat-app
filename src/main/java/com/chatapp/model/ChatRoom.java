package com.chatapp.model;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Represents a chat room in the application
 */
public class ChatRoom {
    private String id;
    private String name;
    private String description;
    private Set<String> users;
    private List<Message> messageHistory;
    private boolean isPrivate;
    private String createdBy;
    private Date createdAt;
    private int maxUsers;
    
    public ChatRoom() {
        this.users = ConcurrentHashMap.newKeySet();
        this.messageHistory = new CopyOnWriteArrayList<>();
        this.createdAt = new Date();
        this.maxUsers = 100; // Default max users
    }
    
    public ChatRoom(String id, String name, String description, String createdBy) {
        this();
        this.id = id;
        this.name = name;
        this.description = description;
        this.createdBy = createdBy;
    }
    
    public void addUser(String username) {
        if (users.size() < maxUsers) {
            users.add(username);
        }
    }
    
    public void removeUser(String username) {
        users.remove(username);
    }
    
    public void addMessage(Message message) {
        messageHistory.add(message);
        // Keep only last 1000 messages to prevent memory issues
        if (messageHistory.size() > 1000) {
            messageHistory.remove(0);
        }
    }
    
    public boolean hasUser(String username) {
        return users.contains(username);
    }
    
    public int getUserCount() {
        return users.size();
    }
    
    public List<Message> getRecentMessages(int count) {
        int startIndex = Math.max(0, messageHistory.size() - count);
        return messageHistory.subList(startIndex, messageHistory.size());
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Set<String> getUsers() { return new HashSet<>(users); }
    public void setUsers(Set<String> users) { this.users = ConcurrentHashMap.newKeySet(users); }
    
    public List<Message> getMessageHistory() { return new ArrayList<>(messageHistory); }
    public void setMessageHistory(List<Message> messageHistory) { 
        this.messageHistory = new CopyOnWriteArrayList<>(messageHistory); 
    }
    
    public boolean isPrivate() { return isPrivate; }
    public void setPrivate(boolean aPrivate) { isPrivate = aPrivate; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    
    public int getMaxUsers() { return maxUsers; }
    public void setMaxUsers(int maxUsers) { this.maxUsers = maxUsers; }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ChatRoom chatRoom = (ChatRoom) obj;
        return id != null && id.equals(chatRoom.id);
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
    
    @Override
    public String toString() {
        return String.format("ChatRoom{id='%s', name='%s', users=%d, messages=%d}", 
                           id, name, users.size(), messageHistory.size());
    }
}
