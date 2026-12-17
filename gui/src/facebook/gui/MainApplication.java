package facebook.gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.io.IOException;
import facebook.User;
import facebook.Post;
import facebook.load;
import facebook.gui.screens.*;
import facebook.*;

public class MainApplication extends JFrame {
    private User currentUser;
    private CardLayout cardLayout;
    private JPanel mainContainer;
    private List<Post> posts = new ArrayList<>();
    private List<User> users = new ArrayList<>();
    
    public MainApplication() {
        setTitle("Facebook");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        
        // Try to load data
        try {
            users = load.loadAllObjectsUsers();
            User.registeredUsers = new ArrayList<>(users);
            posts = load.loadAllObjectsPosts();
            
            
        } catch (ClassNotFoundException | IOException e) {
            users = new ArrayList<>();
            User.registeredUsers = new ArrayList<>();
            posts = new ArrayList<>();
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error loading data: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        
        // Initialize card layout and main container
        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);
        add(mainContainer);

        // Add screens
        mainContainer.add(new LoginScreen(this), "LOGIN");
        mainContainer.add(new RegisterScreen(this), "REGISTER");
        mainContainer.add(new HomeScreen(this), "HOME");
        mainContainer.add(new ProfileScreen(this, currentUser), "PROFILE");
        mainContainer.add(new FriendsScreen(this), "FRIENDS");
        mainContainer.add(new MessengerScreen(this), "MESSENGER");
        mainContainer.add(new SearchScreen(this), "SEARCH");
        mainContainer.add(new NotificationScreen(this), "NOTIFICATIONS");

        // Show login screen by default
        cardLayout.show(mainContainer, "LOGIN");
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public void loginUser(User user) {
        try {
            // Load fresh user data
            List<User> loadedUsers = load.loadAllObjectsUsers();
            for (User loadedUser : loadedUsers) {
                if (loadedUser.getUsername().equals(user.getUsername())) {
                    this.currentUser = loadedUser;  // Set current user once
                    break;
                }
            }
            
            // Refresh screens without reloading user
            for (Component comp : mainContainer.getComponents()) {
                if (comp instanceof MessengerScreen) {
                    ((MessengerScreen) comp).refresh();
                } else if (comp instanceof HomeScreen) {
                    ((HomeScreen) comp).refreshFeed();
                } else if (comp instanceof FriendsScreen) {
                    mainContainer.remove(comp);
                    mainContainer.add(new FriendsScreen(this), "FRIENDS");
                }
            }
            showHomeScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void logout() {
        this.currentUser = null;
        showLoginScreen();
    }
    
    public void showRegisterScreen() {
        cardLayout.show(mainContainer, "REGISTER");
    }
    
    public void showLoginScreen() {
        cardLayout.show(mainContainer, "LOGIN");
        currentUser = null;
    }

    public List<Post> getPosts() {
        return posts;
     }
     public List<User> getUsers() {
        return users;
     }

    public void showHomeScreen() {
        cardLayout.show(mainContainer, "HOME");
    }

    public void showProfileScreen() {
        // Always show current user's profile by default
        User userToDisplay = currentUser;
        
        // Remove old profile screen and create new one with current user
        for (Component comp : mainContainer.getComponents()) {
            if (comp instanceof ProfileScreen) {
                mainContainer.remove(comp);
                break;
            }
        }
        
        // Add new profile screen with current user
        mainContainer.add(new ProfileScreen(this, userToDisplay), "PROFILE");
        cardLayout.show(mainContainer, "PROFILE");
    }

    // Add method to show any user's profile
    public void showUserProfile(int userId) {
        try {
            // Load user from .ser file using ID
            User userToDisplay = null;
            List<User> allUsers = load.loadAllObjectsUsers();
            for (User user : allUsers) {
                if (user.getId() == userId) {
                    userToDisplay = user;
                    break;
                }
            }

            if (userToDisplay != null) {
                // Remove old profile screen
                for (Component comp : mainContainer.getComponents()) {
                    if (comp instanceof ProfileScreen) {
                        mainContainer.remove(comp);
                        break;
                    }
                }
                
                // Add new profile screen with loaded user
                mainContainer.add(new ProfileScreen(this, userToDisplay), "PROFILE");
                cardLayout.show(mainContainer, "PROFILE");
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Could not find user profile", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (ClassNotFoundException | IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error loading profile: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public void showMessengerScreen() {
        for (Component comp : mainContainer.getComponents()) {
            if (comp instanceof MessengerScreen) {
                ((MessengerScreen) comp).refresh();
                break;
            }
        }
        cardLayout.show(mainContainer, "MESSENGER");
    }

    public void showFriendsScreen() {
        // Refresh friends screen before showing it
        for (Component comp : mainContainer.getComponents()) {
            if (comp instanceof FriendsScreen) {
                ((FriendsScreen) comp).refresh();
                break;
            }
        }
        cardLayout.show(mainContainer, "FRIENDS");
    }

    public void showSearchScreen() {
        cardLayout.show(mainContainer, "SEARCH");
    }

    public void setPosts(List<Post> posts) {
        this.posts = posts;
    }

    public void refreshFeed() {
        for (Component comp : mainContainer.getComponents()) {
            if (comp instanceof HomeScreen) {
                ((HomeScreen) comp).refreshFeed();
                break;
            }
        }
    }

    public void addPost(Post post) {
        posts.add(post);
        refreshFeed();
    }

    public void refreshAllScreens() {
        try {
            // Reload all data
            posts = load.loadAllObjectsPosts();
            users = load.loadAllObjectsUsers();
            
            // Update current user
            for (User user : users) {
                if (user.getId() == currentUser.getId()) {
                    currentUser = user;
                    break;
                }
            }

            // Refresh all screens
            for (Component comp : mainContainer.getComponents()) {
                if (comp instanceof HomeScreen) {
                    ((HomeScreen) comp).refreshFeed();
                } else if (comp instanceof ProfileScreen) {
                    mainContainer.remove(comp);
                    mainContainer.add(new ProfileScreen(this, currentUser), "PROFILE");
                }
            }
            
            revalidate();
            repaint();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showNotificationsScreen() {
        for (Component comp : mainContainer.getComponents()) {
            if (comp instanceof NotificationScreen) {
                ((NotificationScreen) comp).refresh();
                break;
            }
        }
        cardLayout.show(mainContainer, "NOTIFICATIONS");
    }

    public void refreshNotifications() {
        for (Component comp : mainContainer.getComponents()) {
            if (comp instanceof NotificationScreen) {
                ((NotificationScreen) comp).refresh();
                break;
            }
        }
    }
}


