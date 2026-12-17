package facebook.gui.screens;

import facebook.*;
import facebook.gui.MainApplication;
import facebook.gui.components.PostCard;
import facebook.gui.dialogs.CreatePostDialog;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HomeScreen extends JPanel {
    private static final long serialVersionUID = 1L;
    private MainApplication mainApp;
    private JPanel feedPanel;
    private JScrollPane scrollPane;
    private static final Color FB_BLUE = new Color(24, 119, 242);

    public HomeScreen(MainApplication mainApp) {
        this.mainApp = mainApp;
        setupPanel();
        createComponents();
        loadFeed();
    }

    private void setupPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
    }

    private void createComponents() {
        // Create navigation bar
        JPanel navBar = createNavigationBar();
        add(navBar, BorderLayout.WEST);

        // Create top bar with create post option
        JPanel topBar = createTopBar();
        add(topBar, BorderLayout.NORTH);

        // Create scrollable feed panel
        feedPanel = new JPanel();
        feedPanel.setLayout(new BoxLayout(feedPanel, BoxLayout.Y_AXIS));
        feedPanel.setBackground(Color.WHITE);

        scrollPane = new JScrollPane(feedPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
        topBar.setPreferredSize(new Dimension(0, 60));

        // Create post button
        JButton createPostButton = new JButton("Create Post");
        createPostButton.setBackground(FB_BLUE);
        createPostButton.setForeground(Color.WHITE);
        createPostButton.addActionListener(e -> showCreatePostDialog());

        // Add components to top bar
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(createPostButton);
        topBar.add(buttonPanel, BorderLayout.EAST);

        return topBar;
    }

    private void loadFeed() {
        feedPanel.removeAll();
        User currentUser = mainApp.getCurrentUser();
        
        try {
            ArrayList<Post> allPosts = new ArrayList<>();
            
            // Add all posts to feed
            for (User user : mainApp.getUsers()) {
                if (user.getPosts() != null) {
                    for (Post post : user.getPosts()) {
                        // Check if post should be visible to current user
                        if (post.privacy_settings == 1 || // Public posts
                            (post.privacy_settings == 2 && // Friends only posts
                             (currentUser.friendsList.contains(user) || user == currentUser))) {
                            allPosts.add(post);
                        }
                    }
                }
            }

            // Sort posts by time (newest first)
            Collections.sort(allPosts, (p1, p2) -> p2.time.compareTo(p1.time));

            // Display posts
            if (!allPosts.isEmpty()) {
                for (Post post : allPosts) {
                    if (!post.is_post_deleted) {
                        PostCard postCard = new PostCard(post, currentUser, mainApp);
                        feedPanel.add(postCard);
                        feedPanel.add(Box.createVerticalStrut(10));
                    }
                }
            } else {
                JLabel noPostsLabel = new JLabel("No posts to display");
                noPostsLabel.setHorizontalAlignment(SwingConstants.CENTER);
                feedPanel.add(noPostsLabel);
            }

        } catch (Exception e) {
            showError("Error loading feed: " + e.getMessage());
        }

        feedPanel.revalidate();
        feedPanel.repaint();
    }

    private boolean isPostVisible(Post post, User currentUser) {
        User postAuthor = post.getUser();
        if (postAuthor == null) {
            return false;
        }

        // Public posts
        if (post.privacy_settings == 1) {
            return true;
        }
        // Friends only posts
        if (post.privacy_settings == 2) {
            return currentUser.friendsList.contains(postAuthor);
        }
        return false;
    }

    private void showCreatePostDialog() {
        CreatePostDialog dialog = new CreatePostDialog(mainApp, this);
        dialog.setVisible(true);
    }

    public void refreshFeed() {
        loadFeed();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private JPanel createNavigationBar() {
        JPanel navBar = new JPanel();
        navBar.setLayout(new BoxLayout(navBar, BoxLayout.Y_AXIS));
        navBar.setBackground(Color.WHITE);
        navBar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.LIGHT_GRAY));
        navBar.setPreferredSize(new Dimension(200, 0));

        // Add navigation buttons
        addNavButton(navBar, "Profile", e -> mainApp.showProfileScreen());
        addNavButton(navBar, "Search", e -> mainApp.showSearchScreen());
        addNavButton(navBar, "Messenger", e -> mainApp.showMessengerScreen());
        addNavButton(navBar, "Friends", e -> mainApp.showFriendsScreen());
        addNavButton(navBar, "Notifications", e -> mainApp.showNotificationsScreen());
        
        // Add logout button at bottom
        navBar.add(Box.createVerticalGlue());
        addNavButton(navBar, "Logout", e -> mainApp.logout());
        navBar.add(Box.createVerticalStrut(20));

        return navBar;
    }

    private void addNavButton(JPanel container, String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(180, 40));
        button.setBackground(FB_BLUE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.addActionListener(listener);
        
        container.add(Box.createVerticalStrut(10));
        container.add(button);
    }
}