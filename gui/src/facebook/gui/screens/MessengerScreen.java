package facebook.gui.screens;

import facebook.*;
import facebook.gui.MainApplication;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MessengerScreen extends JPanel {
    private static final long serialVersionUID = 1L;
    private MainApplication mainApp;
    private User currentUser;
    private User selectedUser;
    private JPanel chatListPanel;
    private JPanel conversationPanel;
    private JTextArea messageInput;
    private messenger currentMessenger;
    private static final Color FB_BLUE = new Color(24, 119, 242);

    public MessengerScreen(MainApplication mainApp) {
        this.mainApp = mainApp;
        setupPanel();
        // Don't create components yet, wait for user login
    }

    public void refresh() {
        removeAll();
        this.currentUser = mainApp.getCurrentUser();
        if (currentUser != null) {
            createComponents();
        } else {
            // Show login message
            setLayout(new BorderLayout());
            JLabel loginLabel = new JLabel("Please log in to view messages", SwingConstants.CENTER);
            loginLabel.setFont(new Font("Arial", Font.BOLD, 16));
            add(loginLabel, BorderLayout.CENTER);
        }
        revalidate();
        repaint();
    }

    private void setupPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
    }

    private void createComponents() {
        setLayout(new BorderLayout());
        
        // Navigation bar with back button
        add(createNavBar(), BorderLayout.NORTH);

        // Split pane for chat list and conversation
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(250);

        // Left side - Chat list
        chatListPanel = new JPanel();
        chatListPanel.setLayout(new BoxLayout(chatListPanel, BoxLayout.Y_AXIS));
        chatListPanel.setBackground(Color.WHITE);
        loadChatList();
        splitPane.setLeftComponent(new JScrollPane(chatListPanel));

        // Right side - Conversation
        JPanel rightPanel = new JPanel(new BorderLayout());
        
        // Conversation panel
        conversationPanel = new JPanel();
        conversationPanel.setLayout(new BoxLayout(conversationPanel, BoxLayout.Y_AXIS));
        conversationPanel.setBackground(Color.WHITE);
        conversationPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        // Add a "stretcher" panel at the top to push messages down
        JPanel stretcher = new JPanel();
        stretcher.setBackground(Color.WHITE);
        conversationPanel.add(stretcher);

        JScrollPane conversationScroll = new JScrollPane(conversationPanel);
        conversationScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        conversationScroll.getVerticalScrollBar().setUnitIncrement(16);
        rightPanel.add(conversationScroll, BorderLayout.CENTER);

        // Message input area
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        messageInput = new JTextArea(3, 20);
        messageInput.setLineWrap(true);
        
        JButton sendButton = new JButton("Send");
        sendButton.setBackground(FB_BLUE);
        sendButton.setForeground(Color.WHITE);
        sendButton.addActionListener(e -> sendMessage());
        
        inputPanel.add(new JScrollPane(messageInput), BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        rightPanel.add(inputPanel, BorderLayout.SOUTH);

        splitPane.setRightComponent(rightPanel);
        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createNavBar() {
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBackground(FB_BLUE);
        navBar.setPreferredSize(new Dimension(0, 50));

        // Back to Home button
        JButton backButton = new JButton("Back to Home");
        backButton.addActionListener(e -> mainApp.showHomeScreen());
        navBar.add(backButton, BorderLayout.WEST);

        return navBar;
    }

    private JPanel createChatListItem(User friend) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);
        item.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        item.setPreferredSize(new Dimension(230, 60));
        item.setMaximumSize(new Dimension(230, 60));

        JLabel nameLabel = new JLabel(friend.getUsername());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        item.add(nameLabel, BorderLayout.CENTER);

        item.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                selectedUser = friend;
                loadConversation(friend);
                item.setBackground(new Color(240, 242, 245));  // Highlight selected chat
            }
        });

        return item;
    }

    private void loadChatList() {
        chatListPanel.removeAll();
        
        try {
            if (currentUser != null && currentUser.friendsList != null) {
                for (User friend : currentUser.friendsList) {
                    chatListPanel.add(createChatListItem(friend));
                    chatListPanel.add(Box.createVerticalStrut(5));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        chatListPanel.revalidate();
        chatListPanel.repaint();
    }

    private void loadConversation(User user) {
        conversationPanel.removeAll();
        
        try {
            List<messenger> allChats = new ArrayList<>();
            try {
                allChats = load.loadAllObjectsMessenger();
            } catch (Exception e) {
                // First time chat, no messages yet
            }
            
            // Find or create chat between these users
            currentMessenger = null;
            for (messenger chat : allChats) {
                if ((chat.user == currentUser.getId() && chat.receiver == user.getId()) ||
                    (chat.user == user.getId() && chat.receiver == currentUser.getId())) {
                    currentMessenger = chat;
                    break;
                }
            }
            
            // Create new chat if none exists
            if (currentMessenger == null) {
                currentMessenger = new messenger(currentUser.getId(), user.getId());
                currentMessenger.messages = new ArrayList<>();
            }
            
            // Display all messages
            if (currentMessenger.messages != null) {
                for (message msg : currentMessenger.messages) {
                    displayMessage(msg);
                }
            }
            
            conversationPanel.revalidate();
            conversationPanel.repaint();
            
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error loading conversation: " + e.getMessage());
        }
    }

    private void displayMessage(message msg) {
        // Create message container
        JPanel messageContainer = new JPanel(new BorderLayout());
        messageContainer.setBackground(Color.WHITE);
        messageContainer.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        messageContainer.setMaximumSize(new Dimension(conversationPanel.getWidth(), 80));

        // Create message bubble
        JPanel bubble = new JPanel();
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        boolean isCurrentUser = msg.sender == currentUser.getId();
        
        bubble.setBackground(isCurrentUser ? FB_BLUE : new Color(240, 242, 245));
        bubble.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(10),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        // Message text
        JLabel messageText = new JLabel(msg.text);
        messageText.setForeground(isCurrentUser ? Color.WHITE : Color.BLACK);
        messageText.setFont(new Font("Arial", Font.PLAIN, 14));
        bubble.add(messageText);


        // Align messages to left or right
        JPanel wrapper = new JPanel(new FlowLayout(
            isCurrentUser ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        wrapper.setBackground(Color.WHITE);
        wrapper.add(bubble);
        messageContainer.add(wrapper, BorderLayout.CENTER);

        // Add to conversation panel
        conversationPanel.add(messageContainer);
        conversationPanel.add(Box.createVerticalStrut(8));  // Fixed gap between messages

        // Scroll to bottom
        SwingUtilities.invokeLater(() -> {
            JScrollPane scrollPane = (JScrollPane) conversationPanel.getParent().getParent();
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    // Add this helper class for rounded borders
    private static class RoundedBorder implements Border {
        private int radius;

        RoundedBorder(int radius) {
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2d.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(radius/2, radius/2, radius/2, radius/2);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    private void sendMessage() {
        if (selectedUser == null || messageInput.getText().trim().isEmpty()) {
            return;
        }

        try {
            String text = messageInput.getText().trim();
            message newMessage = new message(text, currentUser.getId(), selectedUser.getId());
            
            // Add message to current chat
            currentMessenger.messages.add(newMessage);
            save.saveMessenger(currentMessenger);
            if (selectedUser.notifications == null) {
                selectedUser.notifications = new Notifications();
            }
            selectedUser.notifications.addMessageNotification(currentUser, currentMessenger, 1);
            save.saveUsers(selectedUser);
            mainApp.refreshNotifications();
            
            // Update UI
            displayMessage(newMessage);
            messageInput.setText("");
            
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error sending message");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}