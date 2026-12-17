package facebook.gui.components;

import facebook.*;
import facebook.gui.MainApplication;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class NotificationsPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private MainApplication mainApp;
    private JPanel notificationsList;
    private static final Color FB_BLUE = new Color(24, 119, 242);

    public NotificationsPanel(MainApplication mainApp) {
        this.mainApp = mainApp;
        setupPanel();
        createComponents();
        loadNotifications();
    }

    private void setupPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        setPreferredSize(new Dimension(350, 500));
    }

    private void createComponents() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
        
        JLabel titleLabel = new JLabel("Notifications");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        header.add(titleLabel, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        // Notifications list
        notificationsList = new JPanel();
        notificationsList.setLayout(new BoxLayout(notificationsList, BoxLayout.Y_AXIS));
        notificationsList.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(notificationsList);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadNotifications() {
        notificationsList.removeAll();

        User currentUser = mainApp.getCurrentUser();
        if (currentUser.notifications != null) {
            List<Notifications.Notification> notifications = currentUser.notifications.getNotifications();
            
            for (Notifications.Notification notification : notifications) {
                notificationsList.add(createNotificationItem(notification));
                notificationsList.add(Box.createVerticalStrut(1));
            }
        }

        notificationsList.revalidate();
        notificationsList.repaint();
    }

    private JPanel createNotificationItem(Notifications.Notification notification) {
        JPanel item = new JPanel(new BorderLayout(10, 0));
        item.setBackground(notification.isRead() ? Color.WHITE : new Color(240, 242, 245));
        item.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Notification content
        JLabel contentLabel = new JLabel(notification.getMessage());
        contentLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        item.add(contentLabel, BorderLayout.CENTER);

        // Action buttons if needed
        if (notification.getType().equals("FRIEND_REQUEST")) {
            item.add(createFriendRequestActions(notification), BorderLayout.EAST);
        }

        return item;
    }

    private JPanel createFriendRequestActions(Notifications.Notification notification) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        actions.setBackground(null);

        JButton acceptButton = new JButton("Accept");
        acceptButton.setBackground(FB_BLUE);
        acceptButton.setForeground(Color.WHITE);
        
        JButton declineButton = new JButton("Decline");

        actions.add(acceptButton);
        actions.add(declineButton);

        return actions;
    }

    public void refresh() {
        loadNotifications();
    }
}