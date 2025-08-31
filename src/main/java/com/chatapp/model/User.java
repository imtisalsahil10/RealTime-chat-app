package com.chatapp.model;

import java.time.LocalDateTime;

/**
 * Represents a user in the chat application
 */
public class User {
    private String username;
    private String password; // In production, this should be hashed
    private String email;
    private UserStatus status;
    private String currentRoom;
    private LocalDateTime lastSeen;
    private boolean isOnline;
    
    public enum UserStatus {
        ONLINE,
        OFFLINE,
        AWAY,
        BUSY
    }
    
    public User() {
        this.status = UserStatus.OFFLINE;
        this.lastSeen = LocalDateTime.now();
        this.isOnline = false;
    }
    
    public User(String username, String password, String email) {
        this();
        this.username = username;
        this.password = password;
        this.email = email;
    }
    
    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public UserStatus getStatus() { return status; }
    public void setStatus(UserStatus status) { this.status = status; }
    
    public String getCurrentRoom() { return currentRoom; }
    public void setCurrentRoom(String currentRoom) { this.currentRoom = currentRoom; }
    
    public LocalDateTime getLastSeen() { return lastSeen; }
    public void setLastSeen(LocalDateTime lastSeen) { this.lastSeen = lastSeen; }
    
    public boolean isOnline() { return isOnline; }
    public void setOnline(boolean online) { 
        this.isOnline = online; 
        this.status = online ? UserStatus.ONLINE : UserStatus.OFFLINE;
        this.lastSeen = LocalDateTime.now();
    }
    
    public boolean authenticate(String password) {
        return this.password.equals(password);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User user = (User) obj;
        return username != null && username.equals(user.username);
    }
    
    @Override
    public int hashCode() {
        return username != null ? username.hashCode() : 0;
    }
    
    @Override
    public String toString() {
        return String.format("User{username='%s', status=%s, online=%s}", 
                           username, status, isOnline);
    }
}
