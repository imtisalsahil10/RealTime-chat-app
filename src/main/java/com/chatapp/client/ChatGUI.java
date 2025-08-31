package com.chatapp.client;

import com.chatapp.model.Message;
import com.chatapp.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.DefaultCaret;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Vector;

/**
 * Main chat GUI interface
 */
public class ChatGUI extends JFrame {
    private ChatClient client;
    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;
    private JButton emojiButton;
    private JList<String> userList;
    private JComboBox<String> roomComboBox;
    private JLabel statusLabel;
    private JButton privateChatButton;
    private JButton fileButton;
    
    // Emoji panel
    private JPopupMenu emojiMenu;
    private String[] emojis = {"😀", "😂", "😍", "😎", "👍", "👎", "❤️", "🎉", "🔥", "💯"};
    
    public ChatGUI(ChatClient client) {
        this.client = client;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setupEmojiMenu();
    }
    
    private void initializeComponents() {
        // Main chat area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chatArea.setBackground(new Color(248, 249, 250));
        chatArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Auto-scroll to bottom
        DefaultCaret caret = (DefaultCaret) chatArea.getCaret();
        caret.setUpdatePolicy(DefaultCaret.ALWAYS_UPDATE);
        
        // Message input field
        messageField = new JTextField();
        messageField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        // Buttons
        sendButton = new JButton("Send");
        sendButton.setBackground(new Color(0, 123, 255));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        sendButton.setBorderPainted(false);
        sendButton.setFocusPainted(false);
        
        emojiButton = new JButton("😀");
        emojiButton.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        emojiButton.setBorderPainted(false);
        emojiButton.setFocusPainted(false);
        
        fileButton = new JButton("📎");
        fileButton.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        fileButton.setBorderPainted(false);
        fileButton.setFocusPainted(false);
        
        // User list
        userList = new JList<>();
        userList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Room selector
        roomComboBox = new JComboBox<>(new String[]{"general", "random", "help", "off-topic"});
        roomComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Status label
        statusLabel = new JLabel("Connected");
        statusLabel.setForeground(new Color(40, 167, 69));
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        // Private chat button
        privateChatButton = new JButton("Private Chat");
        privateChatButton.setBackground(new Color(108, 117, 125));
        privateChatButton.setForeground(Color.WHITE);
        privateChatButton.setFont(new Font("Segoe UI", Font.BOLD, 11));
        privateChatButton.setBorderPainted(false);
        privateChatButton.setFocusPainted(false);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        setSize(900, 600);
        setMinimumSize(new Dimension(700, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Top panel with room selector and status
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(248, 249, 250));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel roomLabel = new JLabel("Room:");
        roomLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        topPanel.add(roomLabel, BorderLayout.WEST);
        topPanel.add(roomComboBox, BorderLayout.CENTER);
        topPanel.add(statusLabel, BorderLayout.EAST);
        
        // Main content panel
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
        // Chat area with scroll pane
        JScrollPane chatScrollPane = new JScrollPane(chatArea);
        chatScrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        contentPanel.add(chatScrollPane, BorderLayout.CENTER);
        
        // Input panel
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        buttonPanel.add(emojiButton);
        buttonPanel.add(fileButton);
        buttonPanel.add(sendButton);
        
        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(buttonPanel, BorderLayout.EAST);
        
        contentPanel.add(inputPanel, BorderLayout.SOUTH);
        
        // Right panel with user list
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setPreferredSize(new Dimension(200, 0));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
        JLabel userLabel = new JLabel("Online Users");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JScrollPane userScrollPane = new JScrollPane(userList);
        userScrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        rightPanel.add(userLabel, BorderLayout.NORTH);
        rightPanel.add(userScrollPane, BorderLayout.CENTER);
        rightPanel.add(privateChatButton, BorderLayout.SOUTH);
        
        // Add all panels to frame
        add(topPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
    }
    
    private void setupEventHandlers() {
        // Send button action
        sendButton.addActionListener(e -> sendMessage());
        
        // Enter key in message field
        messageField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sendMessage();
                }
            }
        });
        
        // Room selection
        roomComboBox.addActionListener(e -> {
            String selectedRoom = (String) roomComboBox.getSelectedItem();
            if (selectedRoom != null) {
                joinRoom(selectedRoom);
            }
        });
        
        // Private chat button
        privateChatButton.addActionListener(e -> {
            String selectedUser = userList.getSelectedValue();
            if (selectedUser != null && !selectedUser.equals(client.getCurrentUser().getUsername())) {
                startPrivateChat(selectedUser);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Please select a user from the list to start a private chat", 
                    "Private Chat", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        // File button
        fileButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                // TODO: Implement file sharing
                JOptionPane.showMessageDialog(this, 
                    "File sharing feature coming soon!", 
                    "File Share", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }
    
    private void setupEmojiMenu() {
        emojiMenu = new JPopupMenu();
        for (String emoji : emojis) {
            JMenuItem item = new JMenuItem(emoji);
            item.addActionListener(e -> {
                String currentText = messageField.getText();
                messageField.setText(currentText + emoji);
                messageField.requestFocus();
            });
            emojiMenu.add(item);
        }
        
        emojiButton.addActionListener(e -> {
            emojiMenu.show(emojiButton, 0, -emojiMenu.getPreferredSize().height);
        });
    }
    
    private void sendMessage() {
        String message = messageField.getText().trim();
        if (!message.isEmpty()) {
            client.sendMessage(message);
            messageField.setText("");
        }
    }
    
    public void displayMessage(Message message) {
        SwingUtilities.invokeLater(() -> {
            String formattedMessage = formatMessage(message);
            chatArea.append(formattedMessage + "\n");
        });
    }
    
    private String formatMessage(Message message) {
        String timestamp = message.getTimestamp().format(DateTimeFormatter.ofPattern("HH:mm"));
        
        switch (message.getType()) {
            case JOIN:
                return String.format("[%s] 🟢 %s joined the chat", timestamp, message.getSender());
            case LEAVE:
                return String.format("[%s] 🔴 %s left the chat", timestamp, message.getSender());
            case SYSTEM:
                return String.format("[%s] ℹ️ %s", timestamp, message.getContent());
            case PRIVATE:
                return String.format("[%s] 🔒 [Private] %s: %s", timestamp, message.getSender(), message.getContent());
            default:
                return String.format("[%s] %s: %s", timestamp, message.getSender(), message.getContent());
        }
    }
    
    public void updateUserList(List<String> users) {
        SwingUtilities.invokeLater(() -> {
            Vector<String> userVector = new Vector<>(users);
            userList.setListData(userVector);
        });
    }
    
    public void updateStatus(String status, boolean isConnected) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(status);
            statusLabel.setForeground(isConnected ? new Color(40, 167, 69) : new Color(220, 53, 69));
        });
    }
    
    public void joinRoom(String roomId) {
        client.joinRoom(roomId);
        chatArea.setText(""); // Clear chat area when joining new room
        displayMessage(new Message("System", "Joined room: " + roomId, roomId, Message.MessageType.SYSTEM));
    }
    
    private void startPrivateChat(String recipient) {
        String message = JOptionPane.showInputDialog(this, 
            "Enter your message for " + recipient + ":", 
            "Private Message", 
            JOptionPane.PLAIN_MESSAGE);
        
        if (message != null && !message.trim().isEmpty()) {
            client.sendPrivateMessage(recipient, message);
            displayMessage(new Message(client.getCurrentUser().getUsername(), 
                "[Private to " + recipient + "] " + message, 
                "private", Message.MessageType.PRIVATE));
        }
    }
    
    public boolean isFocused() {
        return this.isFocused();
    }
}
