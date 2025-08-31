package com.chatapp.client;

import com.chatapp.model.Message;
import com.chatapp.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Main chat client that handles GUI and network communication
 */
public class ChatClient {
    private static final Logger logger = LoggerFactory.getLogger(ChatClient.class);
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 8080;
    
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private ObjectMapper objectMapper;
    private ExecutorService messageListener;
    private ChatGUI gui;
    private User currentUser;
    private String currentRoom = "general";
    private boolean isConnected = false;
    private NotificationService notificationService;
    
    public ChatClient() {
        this.objectMapper = new ObjectMapper();
        this.messageListener = Executors.newSingleThreadExecutor();
        this.notificationService = new NotificationService();
    }
    
    public void start() {
        // Show login dialog first
        LoginDialog loginDialog = new LoginDialog();
        if (loginDialog.showLogin()) {
            currentUser = loginDialog.getUser();
            connectToServer();
            if (isConnected) {
                createAndShowGUI();
                startMessageListener();
            }
        }
    }
    
    private void connectToServer() {
        try {
            socket = new Socket(SERVER_HOST, SERVER_PORT);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            isConnected = true;
            logger.info("Connected to server");
            
            // Send login message
            sendLoginMessage();
            
        } catch (IOException e) {
            logger.error("Failed to connect to server", e);
            JOptionPane.showMessageDialog(null, 
                "Failed to connect to server: " + e.getMessage(), 
                "Connection Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void sendLoginMessage() {
        try {
            Message loginMessage = new Message(currentUser.getUsername(), "LOGIN", currentRoom, Message.MessageType.SYSTEM);
            String jsonMessage = objectMapper.writeValueAsString(loginMessage);
            out.println(jsonMessage);
        } catch (Exception e) {
            logger.error("Failed to send login message", e);
        }
    }
    
    private void createAndShowGUI() {
        SwingUtilities.invokeLater(() -> {
            gui = new ChatGUI(this);
            gui.setTitle("Chat App - " + currentUser.getUsername());
            
            // Handle window closing
            gui.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    disconnect();
                    System.exit(0);
                }
            });
            
            gui.setVisible(true);
            gui.joinRoom(currentRoom);
        });
    }
    
    private void startMessageListener() {
        messageListener.submit(() -> {
            try {
                String inputLine;
                while (isConnected && (inputLine = in.readLine()) != null) {
                    Message message = objectMapper.readValue(inputLine, Message.class);
                    handleIncomingMessage(message);
                }
            } catch (IOException e) {
                if (isConnected) {
                    logger.error("Error reading from server", e);
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(gui, 
                            "Lost connection to server", 
                            "Connection Lost", 
                            JOptionPane.WARNING_MESSAGE);
                    });
                }
            }
        });
    }
    
    private void handleIncomingMessage(Message message) {
        SwingUtilities.invokeLater(() -> {
            if (gui != null) {
                gui.displayMessage(message);
                
                // Show push notification if window is not focused
                if (!gui.isFocused() && message.getType() == Message.MessageType.TEXT) {
                    notificationService.showNotification(
                        "New Message from " + message.getSender(),
                        message.getContent()
                    );
                }
            }
        });
    }
    
    public void sendMessage(String content) {
        if (isConnected && content != null && !content.trim().isEmpty()) {
            try {
                Message message = new Message(currentUser.getUsername(), content, currentRoom, Message.MessageType.TEXT);
                String jsonMessage = objectMapper.writeValueAsString(message);
                out.println(jsonMessage);
            } catch (Exception e) {
                logger.error("Failed to send message", e);
            }
        }
    }
    
    public void sendPrivateMessage(String recipient, String content) {
        if (isConnected && content != null && !content.trim().isEmpty()) {
            try {
                Message message = new Message(currentUser.getUsername(), content, "private", Message.MessageType.PRIVATE);
                message.setRecipient(recipient);
                String jsonMessage = objectMapper.writeValueAsString(message);
                out.println(jsonMessage);
            } catch (Exception e) {
                logger.error("Failed to send private message", e);
            }
        }
    }
    
    public void joinRoom(String roomId) {
        if (isConnected) {
            try {
                currentRoom = roomId;
                Message joinMessage = new Message(currentUser.getUsername(), "JOIN_ROOM", roomId, Message.MessageType.JOIN);
                String jsonMessage = objectMapper.writeValueAsString(joinMessage);
                out.println(jsonMessage);
            } catch (Exception e) {
                logger.error("Failed to join room", e);
            }
        }
    }
    
    public void disconnect() {
        isConnected = false;
        
        if (messageListener != null) {
            messageListener.shutdown();
        }
        
        if (out != null) {
            out.close();
        }
        
        if (in != null) {
            try {
                in.close();
            } catch (IOException e) {
                logger.error("Error closing input stream", e);
            }
        }
        
        if (socket != null && !socket.isClosed()) {
            try {
                socket.close();
            } catch (IOException e) {
                logger.error("Error closing socket", e);
            }
        }
        
        logger.info("Disconnected from server");
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public String getCurrentRoom() {
        return currentRoom;
    }
    
    public boolean isConnected() {
        return isConnected;
    }
    
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
        } catch (Exception e) {
            logger.warn("Could not set system look and feel", e);
        }
        
        SwingUtilities.invokeLater(() -> {
            ChatClient client = new ChatClient();
            client.start();
        });
    }
}
