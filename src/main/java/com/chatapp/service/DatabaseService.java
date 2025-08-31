package com.chatapp.service;

import com.chatapp.model.Message;
import com.chatapp.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service class for database operations
 */
public class DatabaseService {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseService.class);
    private static final String DB_URL = "jdbc:h2:./chatdb;AUTO_SERVER=TRUE";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";
    
    private static DatabaseService instance;
    private Connection connection;
    
    private DatabaseService() {
        initializeDatabase();
    }
    
    public static synchronized DatabaseService getInstance() {
        if (instance == null) {
            instance = new DatabaseService();
        }
        return instance;
    }
    
    private void initializeDatabase() {
        try {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            createTables();
            logger.info("Database initialized successfully");
        } catch (SQLException e) {
            logger.error("Failed to initialize database", e);
        }
    }
    
    private void createTables() throws SQLException {
        // Users table
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(50) UNIQUE NOT NULL,
                password VARCHAR(255) NOT NULL,
                email VARCHAR(100),
                status VARCHAR(20) DEFAULT 'OFFLINE',
                last_seen TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """;
        
        // Messages table
        String createMessagesTable = """
            CREATE TABLE IF NOT EXISTS messages (
                id VARCHAR(100) PRIMARY KEY,
                sender VARCHAR(50) NOT NULL,
                content TEXT NOT NULL,
                room_id VARCHAR(50) NOT NULL,
                message_type VARCHAR(20) DEFAULT 'TEXT',
                recipient VARCHAR(50),
                timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """;
        
        // Chat rooms table
        String createRoomsTable = """
            CREATE TABLE IF NOT EXISTS chat_rooms (
                id VARCHAR(50) PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                description TEXT,
                is_private BOOLEAN DEFAULT FALSE,
                created_by VARCHAR(50) NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                max_users INT DEFAULT 100
            )
        """;
        
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createMessagesTable);
            stmt.execute(createRoomsTable);
        }
        
        // Insert default users if they don't exist
        insertDefaultUsers();
    }
    
    private void insertDefaultUsers() {
        try {
            if (!userExists("admin")) {
                registerUser("admin", "admin123", "admin@chatapp.com");
            }
            if (!userExists("guest")) {
                registerUser("guest", "guest123", "guest@chatapp.com");
            }
        } catch (SQLException e) {
            logger.error("Failed to insert default users", e);
        }
    }
    
    public boolean registerUser(String username, String password, String email) throws SQLException {
        String sql = "INSERT INTO users (username, password, email) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password); // In production, hash the password
            pstmt.setString(3, email);
            return pstmt.executeUpdate() > 0;
        }
    }
    
    public Optional<User> authenticateUser(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setEmail(rs.getString("email"));
                    user.setStatus(User.UserStatus.valueOf(rs.getString("status")));
                    user.setLastSeen(rs.getTimestamp("last_seen").toLocalDateTime());
                    user.setOnline(true);
                    return Optional.of(user);
                }
            }
        }
        return Optional.empty();
    }
    
    public boolean userExists(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
    
    public void updateUserStatus(String username, User.UserStatus status) throws SQLException {
        String sql = "UPDATE users SET status = ?, last_seen = CURRENT_TIMESTAMP WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            pstmt.setString(2, username);
            pstmt.executeUpdate();
        }
    }
    
    public void saveMessage(Message message) throws SQLException {
        String sql = "INSERT INTO messages (id, sender, content, room_id, message_type, recipient, timestamp) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, message.getId());
            pstmt.setString(2, message.getSender());
            pstmt.setString(3, message.getContent());
            pstmt.setString(4, message.getRoomId());
            pstmt.setString(5, message.getType().name());
            pstmt.setString(6, message.getRecipient());
            pstmt.setTimestamp(7, Timestamp.valueOf(message.getTimestamp()));
            pstmt.executeUpdate();
        }
    }
    
    public List<Message> getRoomMessages(String roomId, int limit) throws SQLException {
        String sql = "SELECT * FROM messages WHERE room_id = ? ORDER BY timestamp DESC LIMIT ?";
        List<Message> messages = new ArrayList<>();
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, roomId);
            pstmt.setInt(2, limit);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Message message = new Message();
                    message.setId(rs.getString("id"));
                    message.setSender(rs.getString("sender"));
                    message.setContent(rs.getString("content"));
                    message.setRoomId(rs.getString("room_id"));
                    message.setType(Message.MessageType.valueOf(rs.getString("message_type")));
                    message.setRecipient(rs.getString("recipient"));
                    message.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
                    messages.add(message);
                }
            }
        }
        
        // Reverse to get chronological order
        List<Message> reversed = new ArrayList<>();
        for (int i = messages.size() - 1; i >= 0; i--) {
            reversed.add(messages.get(i));
        }
        return reversed;
    }
    
    public List<User> getAllUsers() throws SQLException {
        String sql = "SELECT * FROM users ORDER BY username";
        List<User> users = new ArrayList<>();
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                User user = new User();
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setStatus(User.UserStatus.valueOf(rs.getString("status")));
                user.setLastSeen(rs.getTimestamp("last_seen").toLocalDateTime());
                users.add(user);
            }
        }
        
        return users;
    }
    
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Database connection closed");
            }
        } catch (SQLException e) {
            logger.error("Error closing database connection", e);
        }
    }
}
