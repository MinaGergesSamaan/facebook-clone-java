package facebook;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class load {
    public static List<User> loadAllObjectsUsers() throws IOException, ClassNotFoundException {
        List<User> users = new ArrayList<>();
        File directory = new File(dir_setup.Users);
        
        if (!directory.exists()) {
            return users;
        }
        
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".ser"));
        if (files != null) {
            for (File file : files) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                    User user = (User) ois.readObject();
                    users.add(user);
                }
            }
        }
        return users;
    }

    public static List<Post> loadAllObjectsPosts() throws IOException, ClassNotFoundException {
        List<Post> posts = new ArrayList<>();
        File directory = new File(dir_setup.Posts);
        
        if (!directory.exists()) {
            return posts;
        }
        
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".ser"));
        if (files != null) {
            for (File file : files) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                    Post post = (Post) ois.readObject();
                    posts.add(post);
                }
            }
        }
        return posts;
    }

    public static List<messenger> loadAllObjectsMessenger() throws IOException, ClassNotFoundException {
        List<messenger> messages = new ArrayList<>();
        File directory = new File(dir_setup.Messenger);
        
        if (!directory.exists()) {
            return messages;
        }
        
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".ser"));
        if (files != null) {
            for (File file : files) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                    messenger msg = (messenger) ois.readObject();
                    messages.add(msg);
                }
            }
        }
        return messages;
    }
} 