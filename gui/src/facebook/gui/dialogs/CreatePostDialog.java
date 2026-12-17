package facebook.gui.dialogs;

import facebook.*;
import facebook.gui.MainApplication;
import facebook.gui.screens.HomeScreen;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CreatePostDialog extends JDialog {
    private MainApplication mainApp;
    private HomeScreen homeScreen;
    private JTextArea contentArea;
    private JComboBox<String> privacyCombo;

    public CreatePostDialog(MainApplication mainApp, HomeScreen homeScreen) {
        super((Frame) SwingUtilities.getWindowAncestor(homeScreen), "Create Post", true);
        this.mainApp = mainApp;
        this.homeScreen = homeScreen;
        
        setLayout(new BorderLayout(10, 10));
        setSize(400, 300);
        setLocationRelativeTo(homeScreen);
        
        contentArea = new JTextArea();
        privacyCombo = new JComboBox<>(new String[]{"Public", "Friends Only"});
        
        add(new JScrollPane(contentArea), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton postButton = new JButton("Post");
        postButton.addActionListener(e -> handleCreatePost());
        panel.add(privacyCombo);
        panel.add(postButton);
        return panel;
    }

    private void handleCreatePost() {
        String content = contentArea.getText().trim();
        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Post content cannot be empty", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User currentUser = mainApp.getCurrentUser();
            
            // Create new post
            Post newPost = new Post(content, currentUser.getId(), privacyCombo.getSelectedIndex() + 1, new ArrayList<>());
            newPost.reactions = new ArrayList<>();
            newPost.comments = new ArrayList<>();
            
            // Add to user's posts
            if (currentUser.posts == null) {
                currentUser.posts = new ArrayList<>();
            }
            currentUser.posts.add(newPost);
            
            // Add to main posts list
            List<Post> allPosts = mainApp.getPosts();
            allPosts.add(0, newPost);  // Add to beginning of list
            mainApp.setPosts(allPosts);

            // Save everything
            save.savePost(newPost);
            save.saveUsers(currentUser);

            // Refresh UI
            mainApp.refreshAllScreens();
            dispose();

            JOptionPane.showMessageDialog(mainApp, "Post created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error creating post: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
} 