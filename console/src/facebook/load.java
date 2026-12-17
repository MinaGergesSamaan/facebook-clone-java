package facebook;

import java.io.*;
import java.util.ArrayList;
import java.util.List;


public class load {
	
	public static List<message> loadAllObjectsMessage() throws IOException, ClassNotFoundException {
	    List<message> objects = new ArrayList<>();
	    File dir = new File(dir_setup.Message);
	   
	    File[] files = dir.listFiles((d, name) -> name.endsWith(".ser"));
	    if (files != null) {
	        for (File file : files) {
	            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
	            	message obj = (message) ois.readObject();
	                objects.add(obj);
//	                System.out.println("Loaded: " + obj);
	            }
	        }
	    }
	    return objects;
	}
	
	public static List<Requests> loadAllObjectsFriends() throws IOException, ClassNotFoundException {
	    List<Requests> objects = new ArrayList<>();
	    File dir = new File(dir_setup.Friends);
	   
	    File[] files = dir.listFiles((d, name) -> name.endsWith(".ser"));
	    if (files != null) {
	        for (File file : files) {
	            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
	            	Requests obj = (Requests) ois.readObject();
	                objects.add(obj);
//	                System.out.println("Loaded: " + obj);
	            }
	        }
	    }
	    return objects;
	}
	
	public static List<User> loadAllObjectsUsers() throws IOException, ClassNotFoundException {
	    List<User> objects = new ArrayList<>();
	    File dir = new File(dir_setup.Users);
	   
	    File[] files = dir.listFiles((d, name) -> name.endsWith(".ser"));
	    if (files != null) {
	        for (File file : files) {
	            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
	            	User obj = (User) ois.readObject();
	                objects.add(obj);
//	                System.out.println("Loaded: " + obj);
	            }
	        }
	    }
	    return objects;
	}
	
	public static List<Post> loadAllObjectsPosts() throws IOException, ClassNotFoundException {
	    List<Post> objects = new ArrayList<>();
	    File dir = new File(dir_setup.Posts);
	   
	    File[] files = dir.listFiles((d, name) -> name.endsWith(".ser"));
	    if (files != null) {
	        for (File file : files) {
	            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
	            	Post obj = (Post) ois.readObject();
	                objects.add(obj);
//	                System.out.println("Loaded: " + obj);
	            }
	        }
	    }
	    return objects;
	}
	
	public static List<messenger> loadAllObjectsMessenger() throws IOException, ClassNotFoundException {
	    List<messenger> objects = new ArrayList<>();
	    File dir = new File(dir_setup.Messenger);
	   
	    File[] files = dir.listFiles((d, name) -> name.endsWith(".ser"));
	    if (files != null) {
	        for (File file : files) {
	            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
	            	messenger obj = (messenger) ois.readObject();
	                objects.add(obj);
//	                System.out.println("Loaded: " + obj);
	            }
	        }
	    }
	    return objects;
	}
}
