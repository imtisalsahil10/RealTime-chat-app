package com.chatapp.client;

import com.chatapp.model.User;
import com.chatapp.service.DatabaseService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Optional;

/**
 * Login dialog for user authentication
 */
public class LoginDialog extends JDialog {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JButton cancelButton;
    private JLabel statusLabel;
    private User user;
    private boolean loginSuccessful = false;
    private DatabaseService databaseService;
    
    public LoginDialog() {
        this.databaseService = DatabaseService.getInstance();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    private void initializeComponents() {
        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        loginButton = new JButton("Login");
        loginButton.setBackground(new Color(0, 123, 255));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        
        registerButton = new JButton("Register");
        registerButton.setBackground(new Color(40, 167, 69));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        registerButton.setBorderPainted(false);
        registerButton.setFocusPainted(false);
        
        cancelButton = new JButton("Cancel");
        cancelButton.setBackground(new Color(108, 117, 125));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cancelButton.setBorderPainted(false);
        cancelButton.setFocusPainted(false);
        
        statusLabel = new JLabel("Enter your credentials");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(108, 117, 125));
    }
    
    private void setupLayout() {
        setTitle("Chat App Login");
        setModal(true);
        setResizable(false);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);
        
        // Password
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);
        
        // Status label
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(statusLabel, gbc);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        pack();
    }
    
    private void setupEventHandlers() {
        loginButton.addActionListener(e -> performLogin());
        registerButton.addActionListener(e -> performRegistration());
        cancelButton.addActionListener(e -> dispose());
        
        // Enter key in password field
        passwordField.addActionListener(e -> performLogin());
        
        // Focus on username field when dialog opens
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                usernameField.requestFocus();
            }
        });
    }
    
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            updateStatus("Please enter both username and password", false);
            return;
        }
        
        try {
            Optional<User> foundUser = databaseService.authenticateUser(username, password);
            if (foundUser.isPresent()) {
                this.user = foundUser.get();
                this.loginSuccessful = true;
                updateStatus("Login successful!", true);
                dispose();
            } else {
                updateStatus("Invalid username or password", false);
                passwordField.setText("");
                passwordField.requestFocus();
            }
        } catch (Exception ex) {
            updateStatus("Login failed: " + ex.getMessage(), false);
        }
    }
    
    private void performRegistration() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            updateStatus("Please enter both username and password", false);
            return;
        }
        
        if (username.length() < 3) {
            updateStatus("Username must be at least 3 characters", false);
            return;
        }
        
        if (password.length() < 4) {
            updateStatus("Password must be at least 4 characters", false);
            return;
        }
        
        try {
            // Check if user already exists
            if (databaseService.userExists(username)) {
                updateStatus("Username already exists", false);
                return;
            }
            
            // Create new user using the registerUser method
            String email = username + "@chat.app"; // Simple email generation
            boolean success = databaseService.registerUser(username, password, email);
            
            if (success) {
                // Create user object for the session
                User newUser = new User();
                newUser.setUsername(username);
                newUser.setPassword(password);
                newUser.setEmail(email);
                
                this.user = newUser;
                this.loginSuccessful = true;
                updateStatus("Registration successful! Welcome " + username, true);
                
                // Auto-login after registration
                dispose();
            } else {
                updateStatus("Registration failed", false);
            }
            
        } catch (Exception ex) {
            updateStatus("Registration failed: " + ex.getMessage(), false);
        }
    }
    
    private void updateStatus(String message, boolean isSuccess) {
        statusLabel.setText(message);
        statusLabel.setForeground(isSuccess ? new Color(40, 167, 69) : new Color(220, 53, 69));
        statusLabel.repaint();
    }
    
    public boolean showLogin() {
        setVisible(true);
        return loginSuccessful;
    }
    
    public User getUser() {
        return user;
    }
}
