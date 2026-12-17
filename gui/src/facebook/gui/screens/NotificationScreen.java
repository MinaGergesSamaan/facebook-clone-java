package facebook.gui.screens;

import facebook.*;
import facebook.gui.MainApplication;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class NotificationScreen extends JPanel {
    private static final long serialVersionUID = 1L;
    private MainApplication mainApp;
    private User currentUser;
    private static final Color FB_BLUE = new Color(24, 119, 242);
    private JPanel notificationsPanel;

    public NotificationScreen(MainApplication mainApp) {
        this.mainApp = mainApp;
        setupPanel();
    }

    public void refresh() {
        removeAll();
        // Reload current user to get fresh notifications
        try {
            List<User> allUsers = load.loadAllObjectsUsers();
            for (User user : allUsers) {
                if (user.getId() == mainApp.getCurrentUser().getId()) {
                    this.currentUser = user;
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (currentUser != null) {
            createComponents();
        } else {
            showLoginMessage();
        }
        revalidate();
        repaint();
    }

    private void setupPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
    }

    private void showLoginMessage() {
        setLayout(new BorderLayout());
        JLabel loginLabel = new JLabel("Please log in to view notifications", SwingConstants.CENTER);
        loginLabel.setFont(new Font("Arial", Font.BOLD, 16));
        add(loginLabel, BorderLayout.CENTER);
    }

    private void createComponents() {
        setLayout(new BorderLayout(0, 0));
        
        // Navigation bar
        add(createNavBar(), BorderLayout.NORTH);

        // Main content panel with padding
        JPanel contentPanel = new JPanel(new BorderLayout(20, 20));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Notifications panel with sections
        notificationsPanel = new JPanel();
        notificationsPanel.setLayout(new BoxLayout(notificationsPanel, BoxLayout.Y_AXIS));
        notificationsPanel.setBackground(Color.WHITE);

        // Add different sections with visual separation
        if (hasNewNotifications()) {
            addSectionWithHeader("New Notifications", createNewNotificationsPanel());
        }
        addSectionWithHeader("Friend Requests", createFriendRequestsPanel());
        addSectionWithHeader("Recent Activity", createRecentActivityPanel());

        // Scrollable container
        JScrollPane scrollPane = new JScrollPane(notificationsPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBackground(Color.WHITE);
        
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);
    }

    private boolean hasNewNotifications() {
        return currentUser != null && currentUser.notifications != null && 
               !currentUser.notifications.notifications.isEmpty();
    }

    private JPanel createNewNotificationsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);

        // Add all new notifications
        addCommentNotifications(panel);
        addReactionNotifications(panel);
        addMessageNotifications(panel);

        return panel;
    }

    private JPanel createFriendRequestsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);

        if (currentUser.getPendingRequests() != null && !currentUser.getPendingRequests().isEmpty()) {
            for (User requester : currentUser.getPendingRequests()) {
                panel.add(createEnhancedRequestCard(requester));
                panel.add(Box.createVerticalStrut(10));
            }
        } else {
            panel.add(createEmptyStateLabel("No friend requests"));
        }

        return panel;
    }

    private JPanel createRecentActivityPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);

        addNewPostNotifications(panel);

        return panel;
    }

    private void addSectionWithHeader(String title, JPanel contentPanel) {
        // Section container
        JPanel sectionPanel = new JPanel();
        sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.Y_AXIS));
        sectionPanel.setBackground(Color.WHITE);
        sectionPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Styled header
        JLabel header = new JLabel(title);
        header.setFont(new Font("Arial", Font.BOLD, 18));
        header.setForeground(FB_BLUE);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(0, 0, 10, 0)
        ));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        sectionPanel.add(header);
        sectionPanel.add(Box.createVerticalStrut(10));
        sectionPanel.add(contentPanel);

        notificationsPanel.add(sectionPanel);
        notificationsPanel.add(Box.createVerticalStrut(20));
    }

    private JPanel createEnhancedRequestCard(User requester) {
        JPanel card = new JPanel(new BorderLayout(15, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Left side - User info
        JPanel userInfo = new JPanel(new BorderLayout(10, 5));
        userInfo.setBackground(Color.WHITE);

        // Circular avatar placeholder
        JLabel avatar = new JLabel("👤");
        avatar.setFont(new Font("Arial", Font.PLAIN, 24));
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(40, 40));
        
        JLabel nameLabel = new JLabel(requester.getUsername());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        userInfo.add(avatar, BorderLayout.WEST);
        userInfo.add(nameLabel, BorderLayout.CENTER);
        
        card.add(userInfo, BorderLayout.CENTER);

        // Right side - Action buttons
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setBackground(Color.WHITE);

        JButton acceptButton = createStyledButton("Accept", FB_BLUE, Color.WHITE);
        acceptButton.addActionListener(e -> handleAcceptRequest(requester));

        JButton declineButton = createStyledButton("Decline", Color.WHITE, Color.DARK_GRAY);
        declineButton.addActionListener(e -> handleDeclineRequest(requester));

        buttonsPanel.add(acceptButton);
        buttonsPanel.add(declineButton);
        card.add(buttonsPanel, BorderLayout.EAST);

        return card;
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(fg == Color.WHITE ? bg : Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        return button;
    }

    private JLabel createEmptyStateLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        label.setForeground(Color.GRAY);
        label.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        return label;
    }

    private JPanel createNavBar() {
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBackground(FB_BLUE);
        navBar.setPreferredSize(new Dimension(0, 50));

        JButton backButton = new JButton("Back to Home");
        backButton.addActionListener(e -> mainApp.showHomeScreen());
        navBar.add(backButton, BorderLayout.WEST);

        return navBar;
    }

    private void addCommentNotifications(JPanel panel) {
        if (currentUser.notifications != null && currentUser.notifications.notifications != null) {
            for (Notifications.Notification notification : currentUser.notifications.notifications) {
                if (notification.getType().equals("COMMENT")) {
                    panel.add(createNotificationCard(
                        notification.getMessage(),
                        createViewPostButton((Post)notification.relatedObject)
                    ));
                    panel.add(Box.createVerticalStrut(5));
                }
            }
        }
    }

    private void addReactionNotifications(JPanel panel) {
        if (currentUser.notifications != null && currentUser.notifications.notifications != null) {
            for (Notifications.Notification notification : currentUser.notifications.notifications) {
                if (notification.getType().equals("REACTION")) {
                    panel.add(createNotificationCard(
                        notification.getMessage(),
                        createViewPostButton((Post)notification.relatedObject)
                    ));
                    panel.add(Box.createVerticalStrut(5));
                }
            }
        }
    }

    private void addMessageNotifications(JPanel panel) {
        if (currentUser.notifications != null && currentUser.notifications.notifications != null) {
            for (Notifications.Notification notification : currentUser.notifications.notifications) {
                if (notification.getType().equals("MESSAGE")) {
                    panel.add(createNotificationCard(
                        notification.getMessage(),
                        createOpenChatButton(notification.getSender())
                    ));
                    panel.add(Box.createVerticalStrut(5));
                }
            }
        }
    }

    private void addNewPostNotifications(JPanel panel) {
        try {
            List<Post> allPosts = mainApp.getPosts();
            for (Post post : allPosts) {
                User postAuthor = findUser(post.author);
                if (postAuthor != null && 
                    currentUser.friendsList.contains(postAuthor) &&
                    isRecentPost(post)) {
                    panel.add(createNotificationCard(
                        postAuthor.getUsername() + " made a new post: " + post.content,
                        createViewPostButton(post)
                    ));
                    panel.add(Box.createVerticalStrut(5));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addSectionHeader(String title) {
        JLabel header = new JLabel(title);
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        notificationsPanel.add(header);
        notificationsPanel.add(Box.createVerticalStrut(5));
    }

    private JPanel createNotificationCard(String text, JPanel buttonsPanel) {
        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel textLabel = new JLabel(text);
        textLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        card.add(textLabel, BorderLayout.CENTER);

        if (buttonsPanel != null) {
            card.add(buttonsPanel, BorderLayout.EAST);
        }

        return card;
    }

    private JPanel createFriendRequestButtons(User requester) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        panel.setBackground(Color.WHITE);

        JButton acceptButton = new JButton("Accept");
        acceptButton.setBackground(FB_BLUE);
        acceptButton.setForeground(Color.WHITE);
        acceptButton.addActionListener(e -> handleAcceptRequest(requester));

        JButton declineButton = new JButton("Decline");
        declineButton.addActionListener(e -> handleDeclineRequest(requester));

        panel.add(acceptButton);
        panel.add(declineButton);
        return panel;
    }

    private JPanel createViewPostButton(Post post) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBackground(Color.WHITE);
        
        JButton button = new JButton("View Post");
        button.setBackground(FB_BLUE);
        button.setForeground(Color.WHITE);
        button.addActionListener(e -> {
            mainApp.showHomeScreen();
            // TODO: Add logic to scroll to specific post
        });
        
        panel.add(button);
        return panel;
    }

    private JPanel createOpenChatButton(User user) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBackground(Color.WHITE);
        
        JButton button = new JButton("Open Chat");
        button.setBackground(FB_BLUE);
        button.setForeground(Color.WHITE);
        button.addActionListener(e -> {
            mainApp.showMessengerScreen();
            // TODO: Add logic to open specific chat
        });
        
        panel.add(button);
        return panel;
    }

    private void handleAcceptRequest(User requester) {
        try {
            Requests req = new Requests(currentUser);
            req.Accept_Request(requester);
            refresh();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error accepting request", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeclineRequest(User requester) {
        try {
            Requests req = new Requests(currentUser);
            req.Remove_Request(requester);
            refresh();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error declining request", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private User findUser(int userId) {
        try {
            for (User user : mainApp.getUsers()) {
                if (user.getId() == userId) {
                    return user;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private boolean isRecentPost(Post post) {
        // You can define what counts as "recent" here
        return true;  // For now, show all posts
    }
} 