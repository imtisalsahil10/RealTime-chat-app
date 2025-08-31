package com.chatapp.client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Service for displaying push notifications
 */
public class NotificationService {
    private static final int NOTIFICATION_WIDTH = 300;
    private static final int NOTIFICATION_HEIGHT = 80;
    private static final int DISPLAY_TIME = 5000; // 5 seconds
    
    public void showNotification(String title, String message) {
        SwingUtilities.invokeLater(() -> {
            NotificationWindow notification = new NotificationWindow(title, message);
            notification.showNotification();
        });
    }
    
    /**
     * Custom notification window
     */
    private static class NotificationWindow extends JWindow {
        private JLabel titleLabel;
        private JLabel messageLabel;
        private JButton closeButton;
        private Timer autoCloseTimer;
        
        public NotificationWindow(String title, String message) {
            initializeComponents(title, message);
            setupLayout();
            setupEventHandlers();
            setupTimer();
        }
        
        private void initializeComponents(String title, String message) {
            titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            titleLabel.setForeground(Color.WHITE);
            
            messageLabel = new JLabel(message);
            messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            messageLabel.setForeground(Color.WHITE);
            
            closeButton = new JButton("×");
            closeButton.setFont(new Font("Arial", Font.BOLD, 16));
            closeButton.setForeground(Color.WHITE);
            closeButton.setBackground(new Color(220, 53, 69));
            closeButton.setBorderPainted(false);
            closeButton.setFocusPainted(false);
            closeButton.setPreferredSize(new Dimension(25, 25));
        }
        
        private void setupLayout() {
            setSize(NOTIFICATION_WIDTH, NOTIFICATION_HEIGHT);
            setAlwaysOnTop(true);
            
            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBackground(new Color(52, 58, 64));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
            
            // Top panel with title and close button
            JPanel topPanel = new JPanel(new BorderLayout());
            topPanel.setOpaque(false);
            topPanel.add(titleLabel, BorderLayout.WEST);
            topPanel.add(closeButton, BorderLayout.EAST);
            
            mainPanel.add(topPanel, BorderLayout.NORTH);
            mainPanel.add(messageLabel, BorderLayout.CENTER);
            
            setContentPane(mainPanel);
        }
        
        private void setupEventHandlers() {
            closeButton.addActionListener(e -> closeNotification());
            
            // Click to focus the main window
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    closeNotification();
                    // TODO: Focus the main chat window
                }
            });
        }
        
        private void setupTimer() {
            autoCloseTimer = new Timer(DISPLAY_TIME, e -> closeNotification());
        }
        
        public void showNotification() {
            // Position in bottom-right corner
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            int x = screenSize.width - NOTIFICATION_WIDTH - 20;
            int y = screenSize.height - NOTIFICATION_HEIGHT - 40;
            setLocation(x, y);
            
            setVisible(true);
            autoCloseTimer.start();
        }
        
        private void closeNotification() {
            if (autoCloseTimer != null) {
                autoCloseTimer.stop();
            }
            dispose();
        }
    }
}
