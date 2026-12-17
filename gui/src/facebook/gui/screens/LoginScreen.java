package facebook.gui.screens;

import facebook.*;
import facebook.gui.MainApplication;
import javax.swing.*;
import java.awt.*;

public class LoginScreen extends JPanel {
    private static final long serialVersionUID = 1L;
    private MainApplication mainApp;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private static final Color FB_BLUE = new Color(24, 119, 242);

    public LoginScreen(MainApplication mainApp) {
        this.mainApp = mainApp;
        setupPanel();
        createLoginForm();
    }

    private void setupPanel() {
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);
    }

    private void createLoginForm() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Facebook Logo/Title
        JLabel titleLabel = new JLabel("facebook");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 48));
        titleLabel.setForeground(FB_BLUE);
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(titleLabel, gbc);

        // Username field
        gbc.gridy++;
        gbc.gridwidth = 1;
        usernameField = new JTextField(20);
        usernameField.setPreferredSize(new Dimension(200, 30));
        formPanel.add(createFieldPanel("Username", usernameField), gbc);

        // Password field
        gbc.gridy++;
        passwordField = new JPasswordField(20);
        passwordField.setPreferredSize(new Dimension(200, 30));
        formPanel.add(createFieldPanel("Password", passwordField), gbc);

        // Login button
        gbc.gridy++;
        JButton loginButton = new JButton("Log In");
        loginButton.setPreferredSize(new Dimension(200, 40));
        loginButton.setBackground(FB_BLUE);
        loginButton.setForeground(Color.WHITE);
        loginButton.addActionListener(e -> handleLogin());
        formPanel.add(loginButton, gbc);

        // Register link
        gbc.gridy++;
        JButton registerLink = new JButton("Create New Account");
        registerLink.setBorderPainted(false);
        registerLink.setContentAreaFilled(false);
        registerLink.setForeground(FB_BLUE);
        registerLink.addActionListener(e -> mainApp.showRegisterScreen());
        formPanel.add(registerLink, gbc);

        add(formPanel);
    }

    private JPanel createFieldPanel(String labelText, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);
        JLabel label = new JLabel(labelText);
        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        
        User user = validateLogin(username, password);
        if (user != null) {
            mainApp.loginUser(user);
            mainApp.showHomeScreen();
        } else {
            showError("Invalid username or password");
        }
    }

    private User validateLogin(String username, String password) {
        for (User user : mainApp.getUsers()) {
            if ((user.getUsername().equals(username) || user.getEmail().equals(username)) 
                && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Login Error", JOptionPane.ERROR_MESSAGE);
    }
}