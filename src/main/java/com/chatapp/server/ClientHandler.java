package com.chatapp.server;

import com.chatapp.model.Message;
import com.chatapp.model.User;
import com.chatapp.service.DatabaseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;
import java.util.Optional;

/**
 * Handles individual client connections and message processing
 */
public class ClientHandler implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(ClientHandler.class);
    
    private Socket clientSocket;
    private ChatServer server;
    private String username;
    private String currentRoom;
    private BufferedReader in;
    private PrintWriter out;
    private ObjectMapper objectMapper;
    private boolean isConnected;
    
    public ClientHandler(Socket socket, ChatServer server) {
        this.clientSocket = socket;
        this.server = server;
        this.objectMapper = server.getObjectMapper();
        this.isConnected = true;
        this.currentRoom = "general"; // Default room
    }
    
    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            out = new PrintWriter(clientSocket.getOutputStream(), true);
            
            // Handle client messages
            String inputLine;
            while (isConnected && (inputLine = in.readLine()) != null) {
                processMessage(inputLine);
            }
        } catch (IOException e) {
            logger.error("Error handling client connection", e);
        } finally {
            disconnect();
        }
    }
    
    private void processMessage(String messageJson) {
        try {
            Message message = objectMapper.readValue(messageJson, Message.class);
            
            switch (message.getType()) {
                case TEXT:
                    handleTextMessage(message);
                    break;
                case JOIN:
                    handleJoinMessage(message);
                    break;
                case LEAVE:
                    handleLeaveMessage(message);
                    break;
                case PRIVATE:
                    handlePrivateMessage(message);
                    break;
                default:
                    logger.warn("Unknown message type: " + message.getType());
            }
        } catch (Exception e) {
            logger.error("Error processing message: " + messageJson, e);
        }
    }
    
    private void handleTextMessage(Message message) {
        if (username != null && currentRoom.equals(message.getRoomId())) {
            server.broadcastMessage(message);
        }
    }
    
    private void handleJoinMessage(Message message) {
        // Extract username from join message content
        String[] parts = message.getContent().split(":");
        if (parts.length >= 2) {
            String username = parts[0].trim();
            String password = parts[1].trim();
            
            // Authenticate user
            DatabaseService dbService = server.getDatabaseService();
            try {
                Optional<User> user = dbService.authenticateUser(username, password);
                if (user.isPresent()) {
                    this.username = username;
                    server.addClient(username, this);
                    
                    // Update user status
                    dbService.updateUserStatus(username, User.UserStatus.ONLINE);
                    
                    // Join the room
                    server.joinRoom(username, currentRoom);
                    
                    // Send success response
                    Message response = new Message("system", "Login successful", currentRoom, Message.MessageType.SYSTEM);
                    sendMessage(response);
                    
                    logger.info("User authenticated and joined: " + username);
                } else {
                    // Send error response
                    Message errorResponse = new Message("system", "Invalid username or password", currentRoom, Message.MessageType.SYSTEM);
                    sendMessage(errorResponse);
                    logger.warn("Failed authentication attempt for: " + username);
                }
            } catch (Exception e) {
                logger.error("Error during authentication", e);
                Message errorResponse = new Message("system", "Authentication error", currentRoom, Message.MessageType.SYSTEM);
                sendMessage(errorResponse);
            }
        }
    }
    
    private void handleLeaveMessage(Message message) {
        if (username != null) {
            server.leaveRoom(username, currentRoom);
            server.removeClient(username);
            
            // Update user status
            try {
                DatabaseService dbService = server.getDatabaseService();
                dbService.updateUserStatus(username, User.UserStatus.OFFLINE);
            } catch (Exception e) {
                logger.error("Error updating user status", e);
            }
            
            logger.info("User left: " + username);
        }
    }
    
    private void handlePrivateMessage(Message message) {
        if (username != null) {
            message.setSender(username);
            server.sendPrivateMessage(message);
        }
    }
    
    public void sendMessage(Message message) {
        if (isConnected && out != null) {
            try {
                String messageJson = objectMapper.writeValueAsString(message);
                out.println(messageJson);
            } catch (Exception e) {
                logger.error("Error sending message to client", e);
                disconnect();
            }
        }
    }
    
    public void disconnect() {
        isConnected = false;
        
        // Remove from server
        if (username != null) {
            server.removeClient(username);
            
            // Update user status
            try {
                DatabaseService dbService = server.getDatabaseService();
                dbService.updateUserStatus(username, User.UserStatus.OFFLINE);
            } catch (Exception e) {
                logger.error("Error updating user status on disconnect", e);
            }
        }
        
        // Close streams
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
        } catch (IOException e) {
            logger.error("Error closing client connection", e);
        }
        
        logger.info("Client disconnected: " + (username != null ? username : "unknown"));
    }
    
    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getCurrentRoom() { return currentRoom; }
    public void setCurrentRoom(String currentRoom) { this.currentRoom = currentRoom; }
    
    public boolean isConnected() { return isConnected; }
    public void setConnected(boolean connected) { isConnected = connected; }
}

