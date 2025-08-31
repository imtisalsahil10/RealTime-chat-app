package com.chatapp.client;

import java.io.*;
import java.net.*;

/**
 * Simplified chat client without external dependencies
 */
public class SimpleChatClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 8080;
    
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private BufferedReader userInput;
    private String username;
    private boolean isConnected = false;
    
    public SimpleChatClient() {
        this.userInput = new BufferedReader(new InputStreamReader(System.in));
    }
    
    public void start() {
        try {
            // Get username
            System.out.print("Enter your username: ");
            username = userInput.readLine();
            
            if (username == null || username.trim().isEmpty()) {
                System.out.println("Invalid username");
                return;
            }
            
            // Connect to server
            connectToServer();
            
            if (isConnected) {
                startChat();
            }
        } catch (IOException e) {
            System.err.println("Error starting client: " + e.getMessage());
        }
    }
    
    private void connectToServer() {
        try {
            socket = new Socket(SERVER_HOST, SERVER_PORT);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            isConnected = true;
            System.out.println("Connected to server!");
            
        } catch (IOException e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
        }
    }
    
    private void startChat() {
        try {
            // Start message listener thread
            Thread listenerThread = new Thread(this::listenForMessages);
            listenerThread.setDaemon(true);
            listenerThread.start();
            
            // Send username to server
            out.println(username);
            
            // Read welcome message
            String welcomeMessage = in.readLine();
            if (welcomeMessage != null) {
                System.out.println(welcomeMessage);
            }
            
            // Main chat loop
            System.out.println("Type your messages (type '/quit' to exit):");
            String message;
            while ((message = userInput.readLine()) != null) {
                if ("/quit".equals(message)) {
                    break;
                }
                out.println(message);
            }
            
        } catch (IOException e) {
            System.err.println("Error in chat: " + e.getMessage());
        } finally {
            disconnect();
        }
    }
    
    private void listenForMessages() {
        try {
            String message;
            while (isConnected && (message = in.readLine()) != null) {
                System.out.println(message);
            }
        } catch (IOException e) {
            if (isConnected) {
                System.err.println("Error reading from server: " + e.getMessage());
            }
        }
    }
    
    private void disconnect() {
        isConnected = false;
        
        if (out != null) {
            out.close();
        }
        
        if (in != null) {
            try {
                in.close();
            } catch (IOException e) {
                System.err.println("Error closing input stream: " + e.getMessage());
            }
        }
        
        if (socket != null && !socket.isClosed()) {
            try {
                socket.close();
            } catch (IOException e) {
                System.err.println("Error closing socket: " + e.getMessage());
            }
        }
        
        System.out.println("Disconnected from server");
    }
    
    public static void main(String[] args) {
        SimpleChatClient client = new SimpleChatClient();
        client.start();
    }
}
