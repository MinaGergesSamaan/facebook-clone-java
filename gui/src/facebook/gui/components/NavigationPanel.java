package facebook.gui.components;

import javax.swing.*;
import java.awt.*;
import facebook.gui.MainApplication;

public class NavigationPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private MainApplication mainApp;
    private static final Color FB_BLUE = new Color(24, 119, 242);

    public NavigationPanel(MainApplication mainApp) {
        this.mainApp = mainApp;
        setupPanel();
        addNavigationButtons();
    }

    private void setupPanel() {
        setPreferredSize(new Dimension(250, 0));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.LIGHT_GRAY));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    private void addNavigationButtons() {
        add(Box.createVerticalStrut(20));
        addNavButton("Home", e -> showScreen("HOME"));
        addNavButton("Profile", e -> showScreen("PROFILE"));
        addNavButton("Friends", e -> showScreen("FRIENDS"));
        addNavButton("Messenger", e -> showScreen("MESSENGER"));
        addNavButton("Notifications", e -> showNotifications());
        
        add(Box.createVerticalGlue());
        addNavButton("Logout", e -> mainApp.logout());
        add(Box.createVerticalStrut(20));
    }

    private void addNavButton(String text, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(220, 40));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBackground(FB_BLUE);
        button.setForeground(Color.WHITE);
        button.addActionListener(listener);
        
        add(button);
        add(Box.createVerticalStrut(10));
    }

    private void showScreen(String screenName) {
        ((CardLayout) mainApp.getContentPane().getLayout()).show(mainApp.getContentPane(), screenName);
    }

    private void showNotifications() {
        // TODO: Implement notifications dialog
    }
}