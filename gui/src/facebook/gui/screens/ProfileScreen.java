package facebook.gui.screens;

import facebook.*;
import facebook.gui.MainApplication;
import facebook.gui.components.PostCard;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ProfileScreen extends JPanel {
    private static final long serialVersionUID = 1L;
    private MainApplication mainApp;
    private static final Color FB_BLUE = new Color(24, 119, 242);
    private JPanel postsPanel;
    private JPanel infoPanel;
    private User displayedUser;

    public ProfileScreen(MainApplication mainApp, User userToDisplay) {
        this.mainApp = mainApp;
        this.displayedUser = userToDisplay;
        setupPanel();
        createComponents();
    }

    private void setupPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
    }

    private void createComponents() {
        // Top Navigation Bar
        add(createNavBar(), BorderLayout.NORTH);

        // Main Content Panel (split into two sections)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(300);
        
        // Left side - User Info
        infoPanel = createInfoPanel();
        splitPane.setLeftComponent(new JScrollPane(infoPanel));
        
        // Right side - User Posts
        postsPanel = createPostsPanel();
        splitPane.setRightComponent(new JScrollPane(postsPanel));
        
        add(splitPane, BorderLayout.CENTER);
        
        // Load user data
        refreshProfile();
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

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Profile Picture Placeholder
        JLabel pictureLabel = new JLabel("Profile Picture");
        pictureLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(pictureLabel);
        panel.add(Box.createVerticalStrut(20));

        // Only show Edit Profile button if viewing own profile and user is logged in
        if (displayedUser != null && mainApp.getCurrentUser() != null && 
            displayedUser.equals(mainApp.getCurrentUser())) {
            JButton editButton = new JButton("Edit Profile");
            editButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            editButton.addActionListener(e -> handleEditProfile());
            panel.add(editButton);
            panel.add(Box.createVerticalStrut(20));
        }

        return panel;
    }

    private JPanel createPostsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        return panel;
    }

    public void refreshProfile() {
        if (displayedUser == null) {
            showError("No user to display");
            return;
        }

        // Update Info Panel
        infoPanel.removeAll();
        addInfoField("Username", displayedUser.getUsername());
        addInfoField("Full Name", displayedUser.getFullname());
        addInfoField("Email", displayedUser.getEmail());
        addInfoField("Mobile", displayedUser.getMobile());
        
        // Handle potentially null birth date
        String birthDate = displayedUser.getBirth_date() != null ? 
            displayedUser.getBirth_date().toString() : "Not specified";
        addInfoField("Birthday", birthDate);
        
        addInfoField("Gender", displayedUser.gender != null ? displayedUser.gender : "Not specified");

        // Add Friends Count
        int friendCount = displayedUser.getfriendlist() != null ? displayedUser.getfriendlist().size() : 0;
        addInfoField("Friends", String.valueOf(friendCount));

        // Update Posts Panel
        postsPanel.removeAll();
        List<Post> userPosts = displayedUser.getPosts();
        if (userPosts != null && !userPosts.isEmpty()) {
            for (Post post : userPosts) {
                PostCard postCard = new PostCard(post, displayedUser, mainApp);
                postsPanel.add(postCard);
                postsPanel.add(Box.createVerticalStrut(10));
            }
        } else {
            JLabel noPostsLabel = new JLabel("No posts to display");
            noPostsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            postsPanel.add(noPostsLabel);
        }

        // Refresh UI
        revalidate();
        repaint();
    }

    private void addInfoField(String label, String value) {
        JPanel fieldPanel = new JPanel(new BorderLayout(10, 0));
        fieldPanel.setBackground(Color.WHITE);
        fieldPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        fieldPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel labelComponent = new JLabel(label + ":");
        labelComponent.setFont(new Font("Arial", Font.BOLD, 12));
        
        JLabel valueComponent = new JLabel(value);
        valueComponent.setFont(new Font("Arial", Font.PLAIN, 12));

        fieldPanel.add(labelComponent, BorderLayout.WEST);
        fieldPanel.add(valueComponent, BorderLayout.CENTER);

        infoPanel.add(fieldPanel);
        infoPanel.add(Box.createVerticalStrut(10));
    }

    private void handleEditProfile() {
        User currentUser = mainApp.getCurrentUser();
        if (currentUser == null) return;

        // Create edit dialog
        JDialog editDialog = new JDialog((Frame)SwingUtilities.getWindowAncestor(this), "Edit Profile", true);
        editDialog.setLayout(new BorderLayout(10, 10));
        editDialog.setSize(400, 500);
        editDialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Add form fields
        JTextField fullNameField = new JTextField(currentUser.getFullname());
        JTextField emailField = new JTextField(currentUser.getEmail());
        JTextField mobileField = new JTextField(currentUser.getMobile());

        // Add fields to form
        gbc.gridy = 0;
        formPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(fullNameField, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Mobile:"), gbc);
        gbc.gridx = 1;
        formPanel.add(mobileField, gbc);

        // Save button
        JButton saveButton = new JButton("Save Changes");
        saveButton.addActionListener(e -> {
            currentUser.setFullname(fullNameField.getText());
            currentUser.setEmail(emailField.getText());
            currentUser.setMobile(mobileField.getText());
            
            try {
                save.saveUsers(currentUser);
                editDialog.dispose();
                refreshProfile();
            } catch (Exception ex) {
                showError("Failed to save changes: " + ex.getMessage());
            }
        });

        editDialog.add(formPanel, BorderLayout.CENTER);
        editDialog.add(saveButton, BorderLayout.SOUTH);
        editDialog.setVisible(true);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}