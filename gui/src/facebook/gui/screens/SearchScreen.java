package facebook.gui.screens;

import facebook.*;
import facebook.gui.MainApplication;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SearchScreen extends JPanel {
    private static final long serialVersionUID = 1L;
    private MainApplication mainApp;
    private JTextField searchField;
    private JPanel resultsPanel;
    private static final Color FB_BLUE = new Color(24, 119, 242);

    public SearchScreen(MainApplication mainApp) {
        this.mainApp = mainApp;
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

        // Search Panel
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Search field and button
        JPanel inputPanel = new JPanel(new BorderLayout(10, 0));
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(0, 40));
        JButton searchButton = new JButton("Search");
        searchButton.setBackground(FB_BLUE);
        searchButton.setForeground(Color.WHITE);
        searchButton.addActionListener(e -> performSearch());

        inputPanel.add(searchField, BorderLayout.CENTER);
        inputPanel.add(searchButton, BorderLayout.EAST);
        searchPanel.add(inputPanel, BorderLayout.NORTH);

        // Results Panel
        resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(resultsPanel);
        scrollPane.setBorder(null);
        searchPanel.add(scrollPane, BorderLayout.CENTER);

        add(searchPanel, BorderLayout.CENTER);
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

    private void performSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) return;

        resultsPanel.removeAll();

        // Initialize search with current users
        List<String> sampleData = new ArrayList<>();
        for (User user : mainApp.getUsers()) {
            sampleData.add("@" + user.getUsername());
        }
        search searchBar = new search(sampleData);

        // Perform search
        int result = searchBar.handleSearch(query, mainApp.getUsers());

        if (result != -1) {
            // User found - show user card
            User foundUser = mainApp.getUsers().get(result);
            resultsPanel.add(createUserResultCard(foundUser));
        } else {
            // No results
            JLabel noResults = new JLabel("No results found");
            noResults.setAlignmentX(Component.CENTER_ALIGNMENT);
            resultsPanel.add(noResults);
        }

        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    private JPanel createUserResultCard(User user) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        // Set fixed size for the card
        card.setPreferredSize(new Dimension(500, 80));  // Width: 500px, Height: 80px
        card.setMaximumSize(new Dimension(500, 80));    // Ensure it doesn't grow
        card.setMinimumSize(new Dimension(500, 80));    // Ensure it doesn't shrink

        // User info
        JLabel nameLabel = new JLabel(user.getUsername());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        card.add(nameLabel, BorderLayout.WEST);

        // Action buttons
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.setBackground(Color.WHITE);

        User currentUser = mainApp.getCurrentUser();
        if (currentUser.friendsList.contains(user)) {
            // Friend options
            addButton(buttonsPanel, "View Profile", e -> mainApp.showUserProfile(user.getId()));
            addButton(buttonsPanel, "Message", e -> mainApp.showMessengerScreen());
            addButton(buttonsPanel, "Unfriend", e -> handleUnfriend(user));
        } else {
            // Non-friend options
            addButton(buttonsPanel, "View Profile", e -> mainApp.showUserProfile(user.getId()));
            addButton(buttonsPanel, "Add Friend", e -> handleAddFriend(user));
        }

        card.add(buttonsPanel, BorderLayout.EAST);
        return card;
    }

    private void addButton(JPanel panel, String text, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        if (text.equals("Add Friend")) {
            button.setBackground(FB_BLUE);
            button.setForeground(Color.WHITE);
        }
        button.addActionListener(listener);
        panel.add(button);
    }

    private void handleAddFriend(User suggestion) {
        try {
            User currentUser = mainApp.getCurrentUser();
            Requests req = new Requests(currentUser);
            req.AddFriend(suggestion);  // Use existing Requests class method
            
            // Save both users
            save.saveUsers(suggestion);
            save.saveUsers(currentUser);
            
            JOptionPane.showMessageDialog(this, 
                "Friend request sent to " + suggestion.getUsername(), 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUnfriend(User user) {
        try {
            Requests req = new Requests(mainApp.getCurrentUser());
            req.Remove_Friend(user);
            JOptionPane.showMessageDialog(this,
                "Unfriended " + user.getUsername(),
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
        } catch (foundException e) {
            JOptionPane.showMessageDialog(this,
                e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}