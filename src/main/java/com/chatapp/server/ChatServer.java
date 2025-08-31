package com.chatapp.server;

import com.chatapp.model.ChatRoom;
import com.chatapp.model.Message;
import com.chatapp.model.User;
import com.chatapp.service.DatabaseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Main chat server that handles client connections and message broadcasting
 */
public class ChatServer {
    private static final Logger logger = LoggerFactory.getLogger(ChatServer.class);
    private static final int PORT = 8080;
    private static final int MAX_CLIENTS = 100;
    
    private ServerSocket serverSocket;
    private Map<String, ClientHandler> clients;
    private Map<String, ChatRoom> chatRooms;
    private ExecutorService clientThreadPool;
    private DatabaseService databaseService;
    private ObjectMapper objectMapper;
    private boolean isRunning;
    
    public ChatServer() {
        this.clients = new ConcurrentHashMap<>();
        this.chatRooms = new ConcurrentHashMap<>();
        this.clientThreadPool = Executors.newFixedThreadPool(MAX_CLIENTS);
        this.databaseService = DatabaseService.getInstance();
        this.objectMapper = new ObjectMapper();
        this.isRunning = false;
        
        // Create default chat room
        createDefaultRoom();
    }
    
    private void createDefaultRoom() {
        ChatRoom generalRoom = new ChatRoom("general", "General", "Main chat room", "system");
        chatRooms.put("general", generalRoom);
        logger.info("Created default chat room: General");
    }
    
    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            isRunning = true;
            logger.info("Chat server started on port " + PORT);
            
            while (isRunning) {
                Socket clientSocket = serverSocket.accept();
                logger.info("New client connected: " + clientSocket.getInetAddress());
                
                ClientHandler clientHandler = new ClientHandler(clientSocket, this);
                clientThreadPool.submit(clientHandler);
            }
        } catch (IOException e) {
            logger.error("Error starting server", e);
        } finally {
            stop();
        }
    }
    
    public void stop() {
        isRunning = false;
        
        // Close all client connections
        for (ClientHandler client : clients.values()) {
            client.disconnect();
        }
        clients.clear();
        
        // Shutdown thread pool
        if (clientThreadPool != null) {
            clientThreadPool.shutdown();
        }
        
        // Close server socket
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                logger.error("Error closing server socket", e);
            }
        }
        
        // Close database connection
        if (databaseService != null) {
            databaseService.close();
        }
        
        logger.info("Chat server stopped");
    }
    
    public void addClient(String username, ClientHandler clientHandler) {
        clients.put(username, clientHandler);
        logger.info("Client added: " + username + " (Total clients: " + clients.size() + ")");
    }
    
    public void removeClient(String username) {
        ClientHandler client = clients.remove(username);
        if (client != null) {
            client.disconnect();
            logger.info("Client removed: " + username + " (Total clients: " + clients.size() + ")");
        }
    }
    
    public void broadcastMessage(Message message) {
        // Save message to database
        try {
            databaseService.saveMessage(message);
        } catch (Exception e) {
            logger.error("Failed to save message to database", e);
        }
        
        // Add message to chat room
        ChatRoom room = chatRooms.get(message.getRoomId());
        if (room != null) {
            room.addMessage(message);
        }
        
        // Broadcast to all clients in the room
        for (ClientHandler client : clients.values()) {
            if (client.getCurrentRoom().equals(message.getRoomId())) {
                client.sendMessage(message);
            }
        }
        
        logger.info("Broadcasted message from " + message.getSender() + " to room " + message.getRoomId());
    }
    
    public void sendPrivateMessage(Message message) {
        // Save private message to database
        try {
            databaseService.saveMessage(message);
        } catch (Exception e) {
            logger.error("Failed to save private message to database", e);
        }
        
        // Send to specific recipient
        ClientHandler recipient = clients.get(message.getRecipient());
        if (recipient != null) {
            recipient.sendMessage(message);
            logger.info("Sent private message from " + message.getSender() + " to " + message.getRecipient());
        }
    }
    
    public void joinRoom(String username, String roomId) {
        ChatRoom room = chatRooms.get(roomId);
        if (room != null) {
            room.addUser(username);
            
            ClientHandler client = clients.get(username);
            if (client != null) {
                client.setCurrentRoom(roomId);
                
                // Send join message
                Message joinMessage = new Message(username, "joined the room", roomId, Message.MessageType.JOIN);
                broadcastMessage(joinMessage);
                
                // Send recent messages to the user
                sendRecentMessages(username, roomId);
                
                logger.info("User " + username + " joined room " + roomId);
            }
        }
    }
    
    public void leaveRoom(String username, String roomId) {
        ChatRoom room = chatRooms.get(roomId);
        if (room != null) {
            room.removeUser(username);
            
            // Send leave message
            Message leaveMessage = new Message(username, "left the room", roomId, Message.MessageType.LEAVE);
            broadcastMessage(leaveMessage);
            
            logger.info("User " + username + " left room " + roomId);
        }
    }
    
    private void sendRecentMessages(String username, String roomId) {
        try {
            ChatRoom room = chatRooms.get(roomId);
            if (room != null) {
                List<Message> recentMessages = room.getRecentMessages(50);
                ClientHandler client = clients.get(username);
                if (client != null) {
                    for (Message message : recentMessages) {
                        client.sendMessage(message);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Failed to send recent messages to " + username, e);
        }
    }
    
    public Map<String, ChatRoom> getChatRooms() {
        return new ConcurrentHashMap<>(chatRooms);
    }
    
    public Map<String, ClientHandler> getClients() {
        return new ConcurrentHashMap<>(clients);
    }
    
    public DatabaseService getDatabaseService() {
        return databaseService;
    }
    
    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }
    
    public static void main(String[] args) {
        ChatServer server = new ChatServer();
        
        // Add shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        
        // Start the server
        server.start();
    }
}
