package facebook.gui.screens;

import facebook.*;
import facebook.gui.MainApplication;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;

public class RegisterScreen extends JPanel {
    private static final long serialVersionUID = 1L;
    private MainApplication mainApp;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField nameField;
    private JTextField emailField;
    private JComboBox<String> dayBox;
    private JComboBox<String> monthBox;
    private JComboBox<String> yearBox;
    private JRadioButton maleButton;
    private JRadioButton femaleButton;
    private static final Color FB_BLUE = new Color(24, 119, 242);

    public RegisterScreen(MainApplication mainApp) {
        this.mainApp = mainApp;
        setupPanel();
        createRegistrationForm();
    }

    private void setupPanel() {
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);
    }

    private void createRegistrationForm() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = new JLabel("Create a New Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(titleLabel, gbc);

        // Name
        gbc.gridy++;
        gbc.gridwidth = 2;
        nameField = new JTextField(30);
        formPanel.add(createFieldPanel("Full Name", nameField), gbc);

        // Email
        gbc.gridy++;
        emailField = new JTextField(30);
        formPanel.add(createFieldPanel("Email", emailField), gbc);

        // Username
        gbc.gridy++;
        usernameField = new JTextField(30);
        formPanel.add(createFieldPanel("Username", usernameField), gbc);

        // Password
        gbc.gridy++;
        passwordField = new JPasswordField(30);
        formPanel.add(createFieldPanel("Password", passwordField), gbc);

        // Birthday
        gbc.gridy++;
        formPanel.add(createBirthdayPanel(), gbc);

        // Gender
        gbc.gridy++;
        formPanel.add(createGenderPanel(), gbc);

        // Register button
        gbc.gridy++;
        JButton registerButton = new JButton("Sign Up");
        registerButton.setPreferredSize(new Dimension(200, 40));
        registerButton.setBackground(FB_BLUE);
        registerButton.setForeground(Color.WHITE);
        registerButton.addActionListener(e -> handleRegistration());
        formPanel.add(registerButton, gbc);

        // Back to login link
        gbc.gridy++;
        JButton loginLink = new JButton("Already have an account?");
        loginLink.setBorderPainted(false);
        loginLink.setContentAreaFilled(false);
        loginLink.setForeground(FB_BLUE);
        loginLink.addActionListener(e -> mainApp.showLoginScreen());
        formPanel.add(loginLink, gbc);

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

    private JPanel createBirthdayPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(Color.WHITE);
        panel.add(new JLabel("Birthday:"));

        // Day
        String[] days = new String[31];
        for (int i = 1; i <= 31; i++) {
            days[i-1] = String.valueOf(i);
        }
        dayBox = new JComboBox<>(days);

        // Month
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", 
                          "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        monthBox = new JComboBox<>(months);

        // Year
        String[] years = new String[100];
        int currentYear = LocalDate.now().getYear();
        for (int i = 0; i < 100; i++) {
            years[i] = String.valueOf(currentYear - i);
        }
        yearBox = new JComboBox<>(years);

        panel.add(dayBox);
        panel.add(monthBox);
        panel.add(yearBox);

        return panel;
    }

    private JPanel createGenderPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(Color.WHITE);
        panel.add(new JLabel("Gender:"));

        maleButton = new JRadioButton("Male");
        femaleButton = new JRadioButton("Female");
        
        ButtonGroup genderGroup = new ButtonGroup();
        genderGroup.add(maleButton);
        genderGroup.add(femaleButton);

        panel.add(maleButton);
        panel.add(femaleButton);

        return panel;
    }

    private void handleRegistration() {
        try {
            // Validate fields
            if (!validateFields()) {
                return;
            }

            // Create new user
            User newUser = createUser();
            
            // Save user
            saveUser(newUser);

            // Show success message and return to login
            JOptionPane.showMessageDialog(this, 
                "Registration successful! Please login.", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            mainApp.showLoginScreen();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Registration failed: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateFields() {
        if (nameField.getText().trim().isEmpty() ||
            emailField.getText().trim().isEmpty() ||
            usernameField.getText().trim().isEmpty() ||
            passwordField.getPassword().length == 0) {
            
            JOptionPane.showMessageDialog(this, 
                "All fields are required", 
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private User createUser() {
        // Get the selected date components
        int day = Integer.parseInt((String)dayBox.getSelectedItem());
        int month = monthBox.getSelectedIndex() + 1;
        int year = Integer.parseInt((String)yearBox.getSelectedItem());
        
        // Create java.sql.Date from components
        java.sql.Date birthDate = java.sql.Date.valueOf(String.format("%d-%02d-%02d", year, month, day));
        
        // Get the selected gender
        String gender = maleButton.isSelected() ? "Male" : "Female";
        
        String Username = usernameField.getText();
        String Password = new String(passwordField.getPassword());
        String Fullname = nameField.getText();
        String Email = emailField.getText();

        User user = new User(
            Username,
            Password,
            Fullname,
            Email,
            "", // mobile
            birthDate
        );
        user.gender = gender;
        System.out.println("User created: " + user);
        return user;
    }

    private void saveUser(User user) throws Exception {
        try {
            // Add to users list
            mainApp.getUsers().add(user);
            // Save to file
            save.saveUsers(user);
            System.out.println("User saved: " + user);
        } catch (IOException e) {
            throw new Exception("Failed to save user: " + e.getMessage());
        }
    }
}