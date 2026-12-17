package facebook.gui.components;

import facebook.*;
import facebook.gui.MainApplication;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PostCard extends JPanel {
    private static final long serialVersionUID = 1L;
    private Post post;
    private User currentUser;
    private static final Color FB_BLUE = new Color(24, 119, 242);
    private JPanel commentsPanel;
    private JTextArea commentInput;
    private MainApplication mainApp;

    public PostCard(Post post, User currentUser, MainApplication mainApp) {
        this.post = post;
        this.currentUser = currentUser;
        this.mainApp = mainApp;
        setupPanel();
        createPostContent();
    }

    private void setupPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
    }

    private void createPostContent() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Header with user info and timestamp
        add(createHeaderPanel(), BorderLayout.NORTH);

        // Post content
        JTextArea contentArea = new JTextArea(post.getContent());
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setBackground(Color.WHITE);
        add(contentArea, BorderLayout.CENTER);

        // Reactions and Comments Panel
        JPanel interactionsPanel = new JPanel();
        interactionsPanel.setLayout(new BoxLayout(interactionsPanel, BoxLayout.Y_AXIS));
        interactionsPanel.setBackground(Color.WHITE);

        // Reactions display
        JPanel reactionsPanel = createReactionsPanel();
        interactionsPanel.add(reactionsPanel);
        interactionsPanel.add(Box.createVerticalStrut(10));

        // Comments section
        JPanel commentsSection = createCommentsSection();
        interactionsPanel.add(commentsSection);

        add(interactionsPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);

        // User info
        User postAuthor = post.getUser();
        JLabel userLabel = new JLabel(postAuthor != null ? postAuthor.getUsername() : "Unknown User");
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        userLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        userLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                mainApp.showUserProfile(postAuthor.getId());
            }
        });
        headerPanel.add(userLabel, BorderLayout.WEST);

        // Privacy indicator
        String privacyText = post.privacy_settings == 1 ? "🌍 Public" : "👥 Friends";
        JLabel privacyLabel = new JLabel(privacyText);
        privacyLabel.setForeground(Color.GRAY);
        headerPanel.add(privacyLabel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createReactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        // Reaction counts and who reacted
        JPanel reactionsInfo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        reactionsInfo.setBackground(Color.WHITE);
        
        if (!post.reactions.isEmpty()) {
            for (react reaction : post.reactions) {
                for (int i = 0; i < reaction.getUserIds().size(); i++) {
                    int userId = reaction.getUserIds().get(i);
                    react.ReactionType type = reaction.getReactions().get(i);
                    User reactUser = findUser(userId);
                    String username = reactUser != null ? reactUser.getUsername() : "Unknown";
                    
                    JLabel reactionLabel = new JLabel(type.getEmoji() + " " + username);
                    reactionLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                    reactionsInfo.add(reactionLabel);
                    reactionsInfo.add(Box.createHorizontalStrut(5));
                }
            }
        }
        panel.add(reactionsInfo, BorderLayout.NORTH);

        // Reaction buttons
        JPanel reactionButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        reactionButtons.setBackground(Color.WHITE);
        String[] reactions = {"👍", "❤️", "😂", "😮", "😢", "😡"};
        for (String emoji : reactions) {
            JButton btn = new JButton(emoji);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.addActionListener(e -> handleReaction(emoji));
            reactionButtons.add(btn);
        }
        panel.add(reactionButtons, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCommentsSection() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("Comments"));

        // Comments display area
        JPanel commentsArea = new JPanel();
        commentsArea.setLayout(new BoxLayout(commentsArea, BoxLayout.Y_AXIS));
        commentsArea.setBackground(Color.WHITE);

        try {
            // Load all posts to get fresh data
            List<Post> allPosts = mainApp.getPosts();
            for (Post loadedPost : allPosts) {
                if (loadedPost.getId() == post.getId()) {
                    post = loadedPost;  // Update to latest version
                    break;
                }
            }

            // Display comments
            if (post.getComments() != null) {
                for (comments comment : post.getComments()) {
                    commentsArea.add(createCommentBubble(comment));
                    commentsArea.add(Box.createVerticalStrut(5));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(commentsArea);
        scrollPane.setPreferredSize(new Dimension(0, 150));
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Comment input area
        JPanel inputArea = new JPanel(new BorderLayout(5, 5));
        inputArea.setBackground(Color.WHITE);
        inputArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JTextField commentInput = new JTextField();
        commentInput.setPreferredSize(new Dimension(0, 30));

        JButton sendButton = new JButton("Comment");
        sendButton.setBackground(FB_BLUE);
        sendButton.setForeground(Color.WHITE);

        sendButton.addActionListener(e -> {
            if (currentUser == null) {
                JOptionPane.showMessageDialog(this, 
                    "Please log in to comment", 
                    "Login Required", 
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            String text = commentInput.getText().trim();
            if (!text.isEmpty()) {
                try {
                    // Create and add comment
                    comments newComment = new comments(currentUser.getUsername(), currentUser.getId(), text);
                    if (post.getComments() == null) {
                        post.setComments(new ArrayList<>());
                    }
                    post.addComment(newComment);
                    save.savePost(post);

                    // Add notification
                    User postAuthor = post.getUser();
                    if (postAuthor.getId() != currentUser.getId()) {
                        if (postAuthor.notifications == null) {
                            postAuthor.notifications = new Notifications();
                        }
                        postAuthor.notifications.addCommentNotification(currentUser, post);
                        save.saveUsers(postAuthor);
                        mainApp.refreshNotifications();
                    }

                    // Update UI
                    commentsArea.add(createCommentBubble(newComment));
                    commentsArea.add(Box.createVerticalStrut(5));
                    commentsArea.revalidate();
                    commentInput.setText("");

                    // Auto-scroll to bottom
                    SwingUtilities.invokeLater(() -> {
                        JScrollBar vertical = scrollPane.getVerticalScrollBar();
                        vertical.setValue(vertical.getMaximum());
                    });

                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, 
                        "Error saving comment", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        inputArea.add(commentInput, BorderLayout.CENTER);
        inputArea.add(sendButton, BorderLayout.EAST);
        panel.add(inputArea, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCommentBubble(comments comment) {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);
        container.setBorder(BorderFactory.createEmptyBorder(3, 5, 3, 5));

        JPanel bubble = new JPanel();
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        boolean isCurrentUser = currentUser != null && comment.getUserId() == currentUser.getId();

        bubble.setBackground(isCurrentUser ? FB_BLUE : new Color(240, 242, 245));
        bubble.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(8),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        // Username
        JLabel nameLabel = new JLabel(comment.getUserName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 11));
        nameLabel.setForeground(isCurrentUser ? Color.WHITE : Color.GRAY);
        bubble.add(nameLabel);

        // Comment text
        JLabel textLabel = new JLabel(comment.getText());
        textLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        textLabel.setForeground(isCurrentUser ? Color.WHITE : Color.BLACK);
        bubble.add(textLabel);

        // Align comments
        JPanel wrapper = new JPanel(new FlowLayout(
            isCurrentUser ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        wrapper.setBackground(Color.WHITE);
        wrapper.add(bubble);
        container.add(wrapper, BorderLayout.CENTER);

        return container;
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

    private void handleReaction(String emoji) {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, 
                "Please log in to react to posts", 
                "Login Required", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        react.ReactionType type = null;
        switch (emoji) {
            case "👍": type = react.ReactionType.LIKE; break;
            case "❤️": type = react.ReactionType.LOVE; break;
            case "😂": type = react.ReactionType.LAUGH; break;
            case "😮": type = react.ReactionType.WOW; break;
            case "😢": type = react.ReactionType.SAD; break;
            case "😡": type = react.ReactionType.ANGRY; break;
        }
        
        if (type != null) {
            if (post.reactions.isEmpty()) {
                post.reactions.add(new react());
            }
            
            // Check if user already reacted
            react currentReaction = post.reactions.get(0);
            int existingIndex = -1;
            for (int i = 0; i < currentReaction.getUserIds().size(); i++) {
                if (currentReaction.getUserIds().get(i) == currentUser.getId()) {
                    existingIndex = i;
                    break;
                }
            }
            
            // Remove existing reaction if same type or add new reaction
            if (existingIndex != -1) {
                if (currentReaction.getReactions().get(existingIndex) == type) {
                    currentReaction.getUserIds().remove(existingIndex);
                    currentReaction.getReactions().remove(existingIndex);
                } else {
                    currentReaction.getReactions().set(existingIndex, type);
                }
            } else {
                currentReaction.addReaction(currentUser.getId(), type);
            }
            
            try {
                save.savePost(post);
                // Add notification for new reactions only
                if (existingIndex == -1) {
                    User postAuthor = post.getUser();
                    if (postAuthor.getId() != currentUser.getId()) {
                        if (postAuthor.notifications == null) {
                            postAuthor.notifications = new Notifications();
                        }
                        postAuthor.notifications.addReactionNotification(currentUser, type, "post");
                        save.saveUsers(postAuthor);
                        mainApp.refreshNotifications();
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            
            // Update only reactions panel
            JPanel interactionsPanel = (JPanel) getComponent(2);
            JPanel reactionsPanel = (JPanel) interactionsPanel.getComponent(0);
            reactionsPanel.removeAll();
            reactionsPanel = createReactionsPanel();
            interactionsPanel.remove(0);
            interactionsPanel.add(reactionsPanel, 0);
            interactionsPanel.revalidate();
            interactionsPanel.repaint();
        }
    }

    private void updateReactionsDisplay(JPanel reactionsPanel) {
        reactionsPanel.removeAll();
        if (!post.reactions.isEmpty()) {
            for (react reaction : post.reactions) {
                for (int i = 0; i < reaction.getUserIds().size(); i++) {
                    react.ReactionType type = reaction.getReactions().get(i);
                    JLabel label = new JLabel(type.getEmoji());
                    reactionsPanel.add(label);
                }
            }
        }
        reactionsPanel.revalidate();
        reactionsPanel.repaint();
    }

    private void updateCommentsDisplay() {
        // Remove old comments
        Component[] components = getComponents();
        for (Component comp : components) {
            if (comp instanceof JScrollPane) {
                remove(comp);
                break;
            }
        }

        // Add new comments
        JPanel commentsPanel = new JPanel();
        commentsPanel.setLayout(new BoxLayout(commentsPanel, BoxLayout.Y_AXIS));
        
        for (comments comment : post.getComments()) {
            JPanel commentCard = new JPanel(new BorderLayout());
            commentCard.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            
            JLabel authorLabel = new JLabel(comment.getUserName() + ": ");
            authorLabel.setFont(new Font("Arial", Font.BOLD, 12));
            
            JLabel contentLabel = new JLabel(comment.getText());
            
            commentCard.add(authorLabel, BorderLayout.WEST);
            commentCard.add(contentLabel, BorderLayout.CENTER);
            
            commentsPanel.add(commentCard);
            commentsPanel.add(Box.createVerticalStrut(5));
        }

        add(new JScrollPane(commentsPanel), BorderLayout.SOUTH);
        revalidate();
        repaint();
    }

    private static class RoundedBorder implements javax.swing.border.Border {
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
}