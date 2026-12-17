package facebook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.List;

public class save {
	
//    public static void saveObjects(List<message> objects) throws IOException {
//        for (message obj : objects) {
//        	saveMessage(obj);
//        }
//    }
//    
    
    
	    
//    public static void saveMessage(message obj) throws IOException {
//        String fileName = dir_setup.Message + obj.getName() + ".ser"; // Use the name as the file name
//        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
//            oos.writeObject(obj);
////            System.out.println("Saved: " + obj);
//        }
//    }
    
    
    public static void saveMessenger(messenger obj) throws IOException {
        String fileName = dir_setup.Messenger + obj.getName() + ".ser"; // Use the name as the file name
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(obj);
            System.out.println("Saved: " + obj);
        }
    }
    
    
    public static void savePost(Post obj) throws IOException {
        String fileName = dir_setup.Posts + obj.getName() + ".ser"; // Use the name as the file name
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(obj);
            System.out.println("Saved: " + obj);
        }
    }
    
    
//    public static void saveFriends(Requests obj) throws IOException {
//        String fileName = dir_setup.Friends + obj.getName() + ".ser"; // Use the name as the file name
//        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
//            oos.writeObject(obj);
////            System.out.println("Saved: " + obj);
//        }
//    }
    
    
    public static void saveUsers(User user) throws IOException {
        String fileName = dir_setup.Users + user.getName() + ".ser"; // Use the name as the file name
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(user);
//            System.out.println("Saved: " + user);
        }
    }
}
