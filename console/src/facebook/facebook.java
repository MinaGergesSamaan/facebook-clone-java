package facebook;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class facebook {

	public static void main(String[] args) {

		dir_setup.setupDirectory();

		List<User> users = new ArrayList<>();
		List<messenger> objects_messenger= new ArrayList<>();
		List<Post> posts = new ArrayList<>();
		List<Notifications> notifications = new ArrayList<>();
		
		try {
			posts = load.loadAllObjectsPosts();
		} catch (ClassNotFoundException | IOException e) {
			e.printStackTrace();
		}
		
		
		try {
			users = load.loadAllObjectsUsers();
			// Initialize notifications for all users if needed
			for (User user : users) {
				if (user.notifications == null) {
					user.notifications = new Notifications();
				}
			}
		} catch (ClassNotFoundException | IOException e) {
			e.printStackTrace();
		}
		
		User.registeredUsers = users;
		User.userIdCounter = users.size();
		Post.postIdCounter = posts.size();
		
		Scanner scanner = new Scanner(System.in);
		
		int current_user = User.login_register(scanner);
		boolean program_on = true;
		User F = users.get(current_user);
		

		while(program_on) {
		    System.out.println("1. Search");
		    System.out.println("2. Profile");
		    System.out.println("3. Notification");
		    System.out.println("4. Feed");
		    System.out.println("5. Edit Post");
		    System.out.println("6. Create Post");
		    System.out.println("7. Friends");
		    System.out.println("8. Friend Requests");
		    System.out.println("9. Messenger");
		    System.out.println("10. Liked");
		    System.out.println("11. Birthdays");
		    System.out.println("12. Logout");
		    System.out.println("13. Exit");
		    System.out.print("Choose an option: ");
		    int choice = scanner.nextInt();
		    scanner.nextLine(); // Consume newline	
			
		    switch (choice) {
	            case 1: // Search
	            	search.Search(F, scanner, users, objects_messenger, current_user, posts);
	            	break;
	            	
	            case 2: // Profile
	            	User.Profile(F);
	            	break;
	            
	            case 3: // Notification
	            	if (F.notifications == null) {
	            		F.notifications = new Notifications();
	            	}
	            	if (!F.notifications.hasNotifications()) {
	            		System.out.println("No notifications available.");
	            	} else {
	            		F.notifications.displayNotifications(F, scanner, users, posts);
	            		try {
	            			save.saveUsers(F);  // Save after viewing notifications to persist read status
	            		} catch (IOException e) {
	            			e.printStackTrace();
	            		}
	            	}
	            	break;
	            	
	            case 4: // Feed
	            	Feed.displayAllPosts(posts, F, users);
	            	break;	
	            	
	            case 5: // Edit Posts
	            	Post.Edit(F, scanner, posts, users);
	            	break;

	            
	            case 6: // Create Post
	            	Post.create_post(F, scanner, users, posts);
	            	break;
	            	
	            case 7: // Friends
	            	Requests.friends(F, scanner, users, objects_messenger, current_user, posts);
	            	break;
	            
	            case 8: // Friend Requests
	            	Requests.requests(F, scanner, users);
	            	break;
	            	
	            case 9: // Messenger
	            	messenger.run(F, scanner, objects_messenger);
    		    	break;


	            case 10: // Liked
	            	User.showLikedPosts(F, users);
	            	break;
	            	
	            case 11: // Birthdays
	            	User.Birthdays(F);
	            	break;
	            
	            case 12: // Logout
	            	current_user = User.login_register(scanner);
	            	F = users.get(current_user);
	            	break;
	         
	            case 13: // Exit
	            	System.out.println("Exiting the system. Goodbye!");
	            	System.exit(0);
	            	break;
	            	
	            default:
	                System.out.println("Invalid choice. Please try again.");
		    }
		}
	}
}