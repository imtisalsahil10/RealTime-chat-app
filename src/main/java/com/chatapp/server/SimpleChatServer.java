package com.chatapp.server;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Simplified chat server without external dependencies
 */
public class SimpleChatServer {
    private static final int PORT = 8080;
    private static final int MAX_CLIENTS = 100;
    
    private ServerSocket serverSocket;
    private Map<String, PrintWriter> clients;
    private ExecutorService clientThreadPool;
    private boolean isRunning;
    
    public SimpleChatServer() {
        this.clients = new ConcurrentHashMap<>();
        this.clientThreadPool = Executors.newFixedThreadPool(MAX_CLIENTS);
        this.isRunning = false;
    }
    
    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            isRunning = true;
            System.out.println("Simple Chat Server started on port " + PORT);
            
            while (isRunning) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket.getInetAddress());
                
                ClientHandler handler = new ClientHandler(clientSocket, this);
                clientThreadPool.submit(handler);
            }
        } catch (IOException e) {
            System.err.println("Error starting server: " + e.getMessage());
        } finally {
            stop();
        }
    }
    
    public void stop() {
        isRunning = false;
        
        // Close all client connections
        for (PrintWriter client : clients.values()) {
            client.close();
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
                System.err.println("Error closing server socket: " + e.getMessage());
            }
        }
        
        System.out.println("Server stopped");
    }
    
    public void addClient(String username, PrintWriter writer) {
        clients.put(username, writer);
        broadcastMessage("SERVER", username + " joined the chat");
        System.out.println("User " + username + " joined");
    }
    
    public void removeClient(String username) {
        clients.remove(username);
        broadcastMessage("SERVER", username + " left the chat");
        System.out.println("User " + username + " left");
    }
    
    public void broadcastMessage(String sender, String content) {
        String message = "[" + new Date() + "] " + sender + ": " + content;
        System.out.println("Broadcasting: " + message);
        
        for (PrintWriter client : clients.values()) {
            try {
                client.println(message);
            } catch (Exception e) {
                System.err.println("Error sending message to client: " + e.getMessage());
            }
        }
    }
    
    public Map<String, PrintWriter> getClients() {
        return new HashMap<>(clients);
    }
    
    private static class ClientHandler implements Runnable {
        private Socket clientSocket;
        private SimpleChatServer server;
        private BufferedReader in;
        private PrintWriter out;
        private String username;
        
        public ClientHandler(Socket socket, SimpleChatServer server) {
            this.clientSocket = socket;
            this.server = server;
        }
        
        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                out = new PrintWriter(clientSocket.getOutputStream(), true);
                
                // Get username
                out.println("Enter your username:");
                username = in.readLine();
                
                if (username != null && !username.trim().isEmpty()) {
                    server.addClient(username, out);
                    
                    // Send welcome message
                    out.println("Welcome to the chat, " + username + "!");
                    
                    // Handle messages
                    String message;
                    while ((message = in.readLine()) != null) {
                        if ("/quit".equals(message)) {
                            break;
                        }
                        server.broadcastMessage(username, message);
                    }
                }
            } catch (IOException e) {
                System.err.println("Error handling client " + username + ": " + e.getMessage());
            } finally {
                if (username != null) {
                    server.removeClient(username);
                }
                try {
                    if (in != null) in.close();
                    if (out != null) out.close();
                    if (clientSocket != null) clientSocket.close();
                } catch (IOException e) {
                    System.err.println("Error closing client connection: " + e.getMessage());
                }
            }
        }
    }
    
    public static void main(String[] args) {
        SimpleChatServer server = new SimpleChatServer();
        
        // Add shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        
        // Start the server
        server.start();
    }
}
