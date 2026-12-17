package facebook.gui.screens;

import facebook.*;
import facebook.gui.MainApplication;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class FriendsScreen extends JPanel {
    private static final long serialVersionUID = 1L;
    private MainApplication mainApp;
    private JTabbedPane tabbedPane;
    private static final Color FB_BLUE = new Color(24, 119, 242);

    public FriendsScreen(MainApplication mainApp) {
        this.mainApp = mainApp;
        setupPanel();
        createComponents();
    }

    private void setupPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
    }

    private void createComponents() {
        // Add navigation bar with back button
        add(createNavBar(), BorderLayout.NORTH);
        
        tabbedPane = new JTabbedPane();
        
        // Friends list tab
        tabbedPane.addTab("Friends", createFriendsPanel());
        
        // Friend requests tab
        tabbedPane.addTab("Friend Requests", createRequestsPanel());
        
        // Suggestions tab
        tabbedPane.addTab("Suggestions", createSuggestionsPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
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

    private JPanel createFriendsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // Check if user is logged in
        if (mainApp.getCurrentUser() == null) {
            JLabel loginLabel = new JLabel("Please log in to view friends");
            loginLabel.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(loginLabel, BorderLayout.CENTER);
            return panel;
        }

        try {
            // Load fresh data
            List<User> allUsers = load.loadAllObjectsUsers();
            User currentUser = null;
            
            // Find current user in loaded data
            for (User user : allUsers) {
                if (user.getId() == mainApp.getCurrentUser().getId()) {
                    currentUser = user;
                    break;
                }
            }

            JPanel friendsListPanel = new JPanel();
            friendsListPanel.setLayout(new BoxLayout(friendsListPanel, BoxLayout.Y_AXIS));
            
            if (currentUser != null && currentUser.friendsList != null) {
                for (User friend : currentUser.friendsList) {
                    // Find full user object for each friend
                    for (User fullUser : allUsers) {
                        if (fullUser.getId() == friend.getId()) {
                            friendsListPanel.add(createFriendCard(fullUser));
                            friendsListPanel.add(Box.createVerticalStrut(5));
                            break;
                        }
                    }
                }
            }

            if (friendsListPanel.getComponentCount() == 0) {
                JLabel noFriendsLabel = new JLabel("No friends to display");
                noFriendsLabel.setHorizontalAlignment(SwingConstants.CENTER);
                friendsListPanel.add(noFriendsLabel);
            }

            panel.add(new JScrollPane(friendsListPanel), BorderLayout.CENTER);
        } catch (Exception e) {
            e.printStackTrace();
            JLabel errorLabel = new JLabel("Error loading friends");
            errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(errorLabel);
        }

        return panel;
    }

    private JScrollPane createRequestsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);

        // Check if user is logged in
        if (mainApp.getCurrentUser() == null) {
            JLabel loginLabel = new JLabel("Please log in to view friend requests");
            loginLabel.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(loginLabel);
            return new JScrollPane(panel);
        }

        try {
            // Load fresh data from database
            List<User> allUsers = load.loadAllObjectsUsers();
            User currentUser = null;
            
            // Find current user in loaded data
            for (User user : allUsers) {
                if (user.getId() == mainApp.getCurrentUser().getId()) {
                    currentUser = user;
                    break;
                }
            }

            if (currentUser != null && currentUser.pendingRequests != null) {
                for (User requester : currentUser.pendingRequests) {
                    // Find full user object for each requester
                    for (User fullUser : allUsers) {
                        if (fullUser.getId() == requester.getId()) {
                            panel.add(createRequestCard(fullUser));
                            panel.add(Box.createVerticalStrut(5));
                            break;
                        }
                    }
                }
            }

            if (panel.getComponentCount() == 0) {
                JLabel noRequestsLabel = new JLabel("No friend requests");
                noRequestsLabel.setHorizontalAlignment(SwingConstants.CENTER);
                panel.add(noRequestsLabel);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JLabel errorLabel = new JLabel("Error loading requests");
            errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(errorLabel);
        }

        return new JScrollPane(panel);
    }

    private JScrollPane createSuggestionsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);

        User currentUser = mainApp.getCurrentUser();
        if (currentUser != null) {
            // Get friend suggestions using User class logic
            List<User> suggestions = new ArrayList<>();
            for (User user : mainApp.getUsers()) {
                if (!currentUser.friendsList.contains(user) && 
                    !currentUser.getPendingRequests().contains(user) &&
                    user != currentUser) {
                    suggestions.add(user);
                }
            }

            for (User suggestion : suggestions) {
                panel.add(createSuggestionCard(suggestion));
                panel.add(Box.createVerticalStrut(5));
            }
        } else {
            JLabel noSuggestionsLabel = new JLabel("No suggestions available");
            noSuggestionsLabel.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(noSuggestionsLabel);
        }

        return new JScrollPane(panel);
    }

    private JPanel createFriendCard(User friend) {
        try {
            // Load fresh user data for this friend
            List<User> allUsers = load.loadAllObjectsUsers();
            User fullFriend = null;
            
            for (User user : allUsers) {
                if (user.getId() == friend.getId()) {
                    fullFriend = user;
                    break;
                }
            }
            
            if (fullFriend == null) {
                return new JPanel();
            }
            
            final User finalFriend = fullFriend;
            
            JPanel card = new JPanel(new BorderLayout(10, 10));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));

            // Friend info
            JLabel nameLabel = new JLabel(fullFriend.getUsername());
            nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
            card.add(nameLabel, BorderLayout.WEST);

            // Action buttons
            JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonsPanel.setBackground(Color.WHITE);

            JButton viewProfileButton = new JButton("View Profile");
            viewProfileButton.addActionListener(e -> mainApp.showUserProfile(finalFriend.getId()));
            
            JButton messageButton = new JButton("Message");
            messageButton.addActionListener(e -> mainApp.showMessengerScreen());
            
            JButton unfriendButton = new JButton("Unfriend");
            unfriendButton.addActionListener(e -> handleUnfriend(finalFriend));

            buttonsPanel.add(viewProfileButton);
            buttonsPanel.add(messageButton);
            buttonsPanel.add(unfriendButton);

            card.add(buttonsPanel, BorderLayout.EAST);
            return card;
        } catch (Exception e) {
            e.printStackTrace();
            return new JPanel(); // Return empty panel on error
        }
    }

    private JPanel createRequestCard(User requester) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Requester info
        JLabel nameLabel = new JLabel(requester.getUsername());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        card.add(nameLabel, BorderLayout.WEST);

        // Action buttons
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.setBackground(Color.WHITE);

        JButton acceptButton = new JButton("Accept");
        acceptButton.setBackground(FB_BLUE);
        acceptButton.setForeground(Color.WHITE);
        acceptButton.addActionListener(e -> handleAcceptRequest(requester));
        
        JButton declineButton = new JButton("Decline");
        declineButton.addActionListener(e -> handleDeclineRequest(requester));

        buttonsPanel.add(acceptButton);
        buttonsPanel.add(declineButton);

        card.add(buttonsPanel, BorderLayout.EAST);
        return card;
    }

    private void handleUnfriend(User friend) {
        try {
            User currentUser = mainApp.getCurrentUser();
            Requests req = new Requests(currentUser);
            req.Remove_Friend(friend);
            refresh();
            JOptionPane.showMessageDialog(this, 
                "Unfriended " + friend.getUsername(), 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
        } catch (foundException e) {
            JOptionPane.showMessageDialog(this, 
                e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAcceptRequest(User requester) {
        try {
            List<User> allUsers = load.loadAllObjectsUsers();
            User currentUser = null;
            User fullRequester = null;
            
            // Find both users
            for (User user : allUsers) {
                if (user.getId() == mainApp.getCurrentUser().getId()) {
                    currentUser = user;
                }
                if (user.getId() == requester.getId()) {
                    fullRequester = user;
                }
                if (currentUser != null && fullRequester != null) break;
            }

            if (currentUser != null && fullRequester != null) {
                final User finalRequester = fullRequester;
                final User finalCurrentUser = currentUser;  // Create final copy
                
                // Initialize friend lists if null
                if (finalCurrentUser.friendsList == null) {
                    finalCurrentUser.friendsList = new ArrayList<>();
                }
                if (fullRequester.friendsList == null) {
                    fullRequester.friendsList = new ArrayList<>();
                }
                
                // Add each user to the other's friend list
                boolean currentUserAdded = false;
                boolean requesterAdded = false;
                
                for (User friend : finalCurrentUser.friendsList) {
                    if (friend.getId() == finalRequester.getId()) {
                        requesterAdded = true;
                        break;
                    }
                }
                
                for (User friend : fullRequester.friendsList) {
                    if (friend.getId() == finalCurrentUser.getId()) {
                        currentUserAdded = true;
                        break;
                    }
                }
                
                if (!requesterAdded) {
                    finalCurrentUser.friendsList.add(finalRequester);
                }
                if (!currentUserAdded) {
                    fullRequester.friendsList.add(finalCurrentUser);
                }
                
                // Remove from pending requests
                if (finalCurrentUser.pendingRequests != null) {
                    finalCurrentUser.pendingRequests.removeIf(u -> u.getId() == finalRequester.getId());
                }
                if (fullRequester.RequestSent != null) {
                    fullRequester.RequestSent.removeIf(u -> u.getId() == finalCurrentUser.getId());
                }
                
                // Save both users
                save.saveUsers(finalCurrentUser);
                save.saveUsers(fullRequester);
                
                // Update current user in MainApplication
                mainApp.loginUser(finalCurrentUser);
                
                // Refresh UI
                refresh();
                
                JOptionPane.showMessageDialog(this, 
                    "Friend request accepted", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error accepting request: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeclineRequest(User requester) {
        try {
            User currentUser = mainApp.getCurrentUser();
            Requests req = new Requests(currentUser);
            req.Remove_Request(requester);
            refresh();
            JOptionPane.showMessageDialog(this, 
                "Friend request declined", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
        } catch (foundException e) {
            JOptionPane.showMessageDialog(this, 
                e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createSuggestionCard(User suggestion) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Suggestion info
        JLabel nameLabel = new JLabel(suggestion.getUsername());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        card.add(nameLabel, BorderLayout.WEST);

        // Add friend button
        JButton addFriendButton = new JButton("Add Friend");
        addFriendButton.setBackground(FB_BLUE);
        addFriendButton.setForeground(Color.WHITE);
        addFriendButton.addActionListener(e -> handleAddFriend(suggestion));
        card.add(addFriendButton, BorderLayout.EAST);

        return card;
    }

    private void handleAddFriend(User suggestion) {
        try {
            User currentUser = mainApp.getCurrentUser();
            Requests req = new Requests(currentUser);
            req.AddFriend(suggestion);
            refresh();
            JOptionPane.showMessageDialog(this, 
                "Friend request sent to " + suggestion.getUsername(), 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
        } catch (foundException e) {
            JOptionPane.showMessageDialog(this, 
                e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refresh() {
        removeAll();
        createComponents();
        revalidate();
        repaint();
    }
}