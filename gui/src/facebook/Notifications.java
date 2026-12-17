package facebook;

import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.time.MonthDay;
import java.time.ZoneId;

public class Notifications implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public class Notification implements Serializable {
        private static final long serialVersionUID = 1L;
        public String message;
        public String type;
        public LocalDateTime timestamp;
        public boolean isRead;
        public User sourceUser;
        public Object relatedObject;
        
        public Notification(String message, String type, User sourceUser) {
            this.message = message;
            this.type = type;
            this.timestamp = LocalDateTime.now();
            this.isRead = false;
            this.sourceUser = sourceUser;
            this.relatedObject = null;
        }
        
        public Notification(String message, String type, User sourceUser, Object relatedObject) {
            this(message, type, sourceUser);
            this.relatedObject = relatedObject;
        }
        
        @Override
        public String toString() {
            return message + (isRead ? " (read)" : "") + " - " + timestamp;
        }

        public String getMessage() {
            return message;
        }

        public String getType() {
            return type;
        }

        public boolean isRead() {
            return isRead;
        }

        public User getSender() {
            return sourceUser;
        }

        public User getReceiver() {
            return null; // Update this based on your implementation
        }
    }
    
    public ArrayList<Notification> notifications;
    
    public Notifications() {
        this.notifications = new ArrayList<>();
    }
    
    public boolean hasNotifications() {
        return notifications != null && !notifications.isEmpty();
    }
    
    public void addFriendSuggestion(User currentUser, User suggestedUser) {
        Requests requests = new Requests(currentUser);
        
        ArrayList<User> mutuals = requests.Mutual_Friends(suggestedUser);
        if (!mutuals.isEmpty() && 
            !currentUser.getfriendlist().contains(suggestedUser) && 
            !currentUser.getPendingRequests().contains(suggestedUser) && 
            !currentUser.getRequest_sent().contains(suggestedUser) &&
            !currentUser.getfriendsuggestions().contains(suggestedUser)) {
            
            String message = "You have a friend suggestion: " + suggestedUser.getUsername();
            notifications.add(new Notification(message, "FRIEND_SUGGESTION", suggestedUser));
            
            try {
                save.saveUsers(currentUser);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void addFriendRequest(User requestingUser, User currentUser) {
        Requests requests = new Requests(currentUser);
        requests.Friend_Suggestion(requestingUser);
        String message = "You have a friend request from " + requestingUser.getUsername();
        notifications.add(new Notification(message, "FRIEND_REQUEST", requestingUser));
    }

    public void addMessageNotification(User sender, messenger conversation, int messageCount) {
        String message = messageCount == 1 ?
            "You have a new message from " + sender.getUsername() :
            "You have " + messageCount + " new messages from " + sender.getUsername();
        notifications.add(new Notification(message, "MESSAGE", sender, conversation));
        
        try {
            save.saveMessenger(conversation);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void addCommentNotification(User commenter, Post post) {
        String message = commenter.getUsername() + " commented on your post";
        notifications.add(new Notification(message, "COMMENT", commenter));
    }

    public void addReactionNotification(User reactor, react.ReactionType type, String targetType) {
        String message = type.getEmoji() + "      " + reactor.getUsername() + " reacted to your " + targetType;
        notifications.add(new Notification(message, "REACTION", reactor));
    }

    public void addReplyNotification(User replier, comments originalComment, boolean isReaction) {
        String message;
        if (isReaction) {
            message = replier.getUsername() + " reacted to your reply";
        } else {
            message = replier.getUsername() + " replied to your comment";
        }
        notifications.add(new Notification(message, "REPLY", replier, originalComment));
    }

    public void addBirthdayNotification(User birthdayUser) {
        LocalDate today = LocalDate.now();
        LocalDate birthDate = birthdayUser.getBirth_date().toInstant()
            .atZone(ZoneId.systemDefault()).toLocalDate();
        
        if (MonthDay.from(today).equals(MonthDay.from(birthDate))) {
            String message = "Today is " + birthdayUser.getUsername() + "'s birthday";
            notifications.add(new Notification(message, "BIRTHDAY", birthdayUser));
        }
    }

    public void addTagNotification(User tagger, Post post) {
        String message = tagger.getUsername() + " tagged you in a post";
        notifications.add(new Notification(message, "TAG", tagger, post));
    }

    public void displayNotifications(User currentUser, Scanner scanner, List<User> users, List<Post> posts) {
        if (notifications.isEmpty()) {
            System.out.println("No notifications");
            return;
        }

        // Sort notifications by timestamp (newest first)
        Collections.sort(notifications, Comparator.comparing((Notification n) -> n.timestamp).reversed());

        while (true) {
            System.out.println("\nNotifications:");
            for (int i = 0; i < notifications.size(); i++) {
                System.out.println((i + 1) + ". " + notifications.get(i));
            }

            System.out.println("\n0. Back to main menu");
            System.out.print("Select a notification (0-" + notifications.size() + "): ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            if (choice == 0) {
                return;
            }

            if (choice > 0 && choice <= notifications.size()) {
                Notification selected = notifications.get(choice - 1);
                selected.isRead = true;
                handleNotification(selected, currentUser, scanner, users, posts);
            }
        }
    }

    private void handleNotification(Notification notification, User currentUser, Scanner scanner, List<User> users, List<Post> posts) {
        switch (notification.type) {
            case "FRIEND_SUGGESTION":
                handleFriendSuggestion(notification, currentUser, scanner);
                break;
            case "FRIEND_REQUEST":
                handleFriendRequest(notification, currentUser, scanner);
                break;
            case "MESSAGE":
                handleMessage(notification, currentUser, scanner);
                break;
            case "COMMENT":
                handleCommentNotification(notification, currentUser, scanner);
                break;
            case "REACTION":
                handleReactionNotification(notification, currentUser, scanner);
                break;
            case "TAG":
                handlePostInteraction(notification, currentUser, scanner);
                break;
            case "REPLY":
                handleReplyNotification(notification, currentUser, scanner);
                break;
            case "BIRTHDAY":
                handleBirthday(notification, currentUser, scanner, posts, users);
                break;
        }
    }

    private void handleFriendSuggestion(Notification notification, User currentUser, Scanner scanner) {
        User suggestedUser = notification.sourceUser;
        Requests requests = new Requests(currentUser);

        System.out.println("1. Send Friend Request");
        System.out.println("2. Ignore Suggestion");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();

        if (choice == 1) {
            try {
                requests.AddFriend(suggestedUser);
                System.out.println("Friend request sent to " + suggestedUser.getUsername());
            } catch (foundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } else {
            System.out.println("Suggestion ignored");
        }

        try {
            save.saveUsers(currentUser);
            save.saveUsers(suggestedUser);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleFriendRequest(Notification notification, User currentUser, Scanner scanner) {
        User requestingUser = notification.sourceUser;
        Requests requests = new Requests(currentUser);
        
        System.out.println("1. Accept request");
        System.out.println("2. Decline request");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();
        
        if (choice == 1) {
            try {
                requests.Accept_Request(requestingUser);
                System.out.println("Friend request accepted!");
            } catch (foundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } else {
            try {
                requests.Remove_Request(requestingUser);
                System.out.println("Friend request declined!");
            } catch (foundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        
        try {
            save.saveUsers(currentUser);
            save.saveUsers(requestingUser);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleMessage(Notification notification, User currentUser, Scanner scanner) {
        messenger conversation = (messenger) notification.relatedObject;
        System.out.println("\nMessage from: " + notification.sourceUser.getUsername());
        
        // Display the most recent message from this sender
        if (!conversation.messages.isEmpty()) {
            message lastMessage = null;
            // Find the last message from the notification sender
            for (int i = conversation.messages.size() - 1; i >= 0; i--) {
                message msg = conversation.messages.get(i);
                if (msg.sender == notification.sourceUser.getId()) {
                    lastMessage = msg;
                    break;
                }
            }
            if (lastMessage != null) {
                System.out.println("Message: " + lastMessage.text);
            }
        }
        
        System.out.println("\n1. Open Chat");
        System.out.println("2. Back");
        System.out.print("Choose an option: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        if (choice == 1) {
            List<messenger> objects_messenger = new ArrayList<>();
            try {
                objects_messenger = load.loadAllObjectsMessenger();
                // Find the existing conversation if it exists
                for (messenger m : objects_messenger) {
                    if ((m.user == currentUser.getId() && m.receiver == notification.sourceUser.getId()) ||
                        (m.receiver == currentUser.getId() && m.user == notification.sourceUser.getId())) {
                        conversation = m;
                        break;
                    }
                }
            } catch (ClassNotFoundException | IOException e) {
                e.printStackTrace();
            }
            
            // Open the chat with the loaded conversation
            messenger.messenger_chat(
                currentUser.getId(),
                notification.sourceUser.getId(),
                objects_messenger
            );
        }
    }

    private void handlePostInteraction(Notification notification, User currentUser, Scanner scanner) {
        if (notification.relatedObject instanceof Post) {
            Post post = (Post) notification.relatedObject;
            post.display(User.registeredUsers);
            
            System.out.println("\n1. React to post");
            System.out.println("2. Comment on post");
            System.out.println("3. Back");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    Feed.handleReaction(post, currentUser);
                    break;
                case 2:
                    System.out.print("Enter your comment: ");
                    String commentText = scanner.nextLine();
                    comments comment = new comments(currentUser.getUsername(), currentUser.getId(), commentText);
                    post.addComment(comment);
                    break;
            }
        }
    }

    private void handleReplyNotification(Notification notification, User currentUser, Scanner scanner) {
        comments comment = (comments) notification.relatedObject;
        System.out.println(comment.toString());
        
        if (notification.message.contains("reacted")) {
            System.out.println("\n1. Reply to this");
            System.out.println("2. Back");
        } else {
            System.out.println("\n1. Reply to this");
            System.out.println("2. React to this");
            System.out.println("3. Back");
        }
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                System.out.print("Enter your reply: ");
                String replyText = scanner.nextLine();
                comments reply = new comments(currentUser.getUsername(), currentUser.getId(), replyText);
                comment.getReplies().add(reply);
                
                // Only send notification if not replying to own comment
                if (comment.getUserId() != currentUser.getId()) {
                    try {
                        User commentAuthor = User.registeredUsers.get(comment.getUserId());
                        if (commentAuthor.notifications == null) {
                            commentAuthor.notifications = new Notifications();
                        }
                        commentAuthor.notifications.addReplyNotification(currentUser, comment, false);
                        save.saveUsers(commentAuthor);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                break;
            case 2:
                if (!notification.message.contains("reacted")) {
                    handleCommentReaction(comment, currentUser);
                }
                break;
        }
    }

    private void handleBirthday(Notification notification, User currentUser, Scanner scanner, List<Post> posts, List<User> users) {
        System.out.println("1. Create birthday post");
        System.out.println("2. View profile");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 1) {
            System.out.print("Enter your birthday wish: ");
            String content = scanner.nextLine();
            ArrayList<User> tags = new ArrayList<>();
            tags.add(notification.sourceUser);
            Post birthdayPost = new Post(content, currentUser.getId(), 1, tags);
            birthdayPost.createPost(birthdayPost, posts, currentUser, users);
        } else {
            User.Profile(notification.sourceUser);
        }
    }

    private void handleCommentNotification(Notification notification, User currentUser, Scanner scanner) {
        Post post = (Post) notification.relatedObject;
        System.out.println("\nComment:");
        for (comments comment : post.getComments()) {
            if (comment.getUserId() == notification.sourceUser.getId()) {
                System.out.println(comment.toString());
                break;
            }
        }
        
        System.out.println("\n1. Reply to comment");
        System.out.println("2. React to comment");
        System.out.println("3. Back");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                System.out.print("Enter your reply: ");
                String replyText = scanner.nextLine();
                comments reply = new comments(currentUser.getUsername(), currentUser.getId(), replyText);
                // Find the comment and add reply
                for (comments comment : post.getComments()) {
                    if (comment.getUserId() == notification.sourceUser.getId()) {
                        comment.getReplies().add(reply);
                        break;
                    }
                }
                try {
                    save.savePost(post);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            case 2:
                // Find the comment to react to
                for (comments comment : post.getComments()) {
                    if (comment.getUserId() == notification.sourceUser.getId()) {
                        handleCommentReaction(comment, currentUser);
                        break;
                    }
                }
                break;
        }
    }

    private void handleCommentReaction(comments comment, User currentUser) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Choose reaction type:");
            System.out.println("1. 👍 LIKE");
            System.out.println("2. 😂 LAUGH");
            System.out.println("3. ❤️ LOVE");
            System.out.println("4. 😡 ANGRY");
            System.out.println("5. 😮 WOW");
            System.out.println("6. 🤗 CARE");
            System.out.println("7. 😢 SAD");
            
            int reactionType = scanner.nextInt();
            react.ReactionType type = react.ReactionType.LIKE; // Default value
            
            switch (reactionType) {
                case 1:
                    type = react.ReactionType.LIKE;
                    break;
                case 2:
                    type = react.ReactionType.LAUGH;
                    break;
                case 3:
                    type = react.ReactionType.LOVE;
                    break;
                case 4:
                    type = react.ReactionType.ANGRY;
                    break;
                case 5:
                    type = react.ReactionType.WOW;
                    break;
                case 6:
                    type = react.ReactionType.CARE;
                    break;
                case 7:
                    type = react.ReactionType.SAD;
                    break;
            }
            
            // Add the reaction
            comment.addReaction(type.getEmoji());
            
            // Add notification for comment author
            User commentAuthor = User.registeredUsers.get(comment.getUserId());
            if (commentAuthor.notifications == null) {
                commentAuthor.notifications = new Notifications();
            }
            commentAuthor.notifications.addReactionNotification(currentUser, type, "comment");
            
            try {
                save.saveUsers(commentAuthor);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void handleReactionNotification(Notification notification, User currentUser, Scanner scanner) {
        System.out.println("\nReaction Details:");
        System.out.println(notification.message);
        
        if (notification.relatedObject instanceof Post) {
            Post post = (Post) notification.relatedObject;
            System.out.println("\n1. View Post");
            System.out.println("2. React Back");
            System.out.println("3. Back");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    post.display(User.registeredUsers);
                    break;
                case 2:
                    Feed.handleReaction(post, currentUser);
                    break;
            }
        } else if (notification.relatedObject instanceof comments) {
            comments comment = (comments) notification.relatedObject;
            System.out.println("\n1. View Comment");
            System.out.println("2. React Back");
            System.out.println("3. Reply");
            System.out.println("4. Back");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    System.out.println(comment.toString());
                    break;
                case 2:
                    handleCommentReaction(comment, currentUser);
                    break;
                case 3:
                    System.out.print("Enter your reply: ");
                    String replyText = scanner.nextLine();
                    comments reply = new comments(currentUser.getUsername(), currentUser.getId(), replyText);
                    comment.getReplies().add(reply);
                    
                    // Only notify if not replying to own comment
                    if (comment.getUserId() != currentUser.getId()) {
                        User commentAuthor = User.registeredUsers.get(comment.getUserId());
                        if (commentAuthor.notifications == null) {
                            commentAuthor.notifications = new Notifications();
                        }
                        commentAuthor.notifications.addReplyNotification(currentUser, comment, false);
                        try {
                            save.saveUsers(commentAuthor);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                    break;
            }
        }
    }

    public List<Notification> getNotifications() {
        return notifications;
    }

    public void markAsRead(Notification notification) {
        notification.isRead = true;
    }

}
