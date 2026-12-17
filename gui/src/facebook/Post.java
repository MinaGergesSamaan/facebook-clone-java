package facebook;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.LocalTime;	
import java.io.IOException;
import java.io.Serializable;

public class Post implements Serializable {
	private static final long serialVersionUID = 1L;
	public String content;
    public int author;
    public List<react> reactions = new ArrayList<>();
    public List<comments> comments = new ArrayList<>();
    public int shareCount = 0;
    public List<String> mediaFiles = new ArrayList<>();
    public int privacy_settings;
    public int id = 0;
    
    
    public boolean is_post_deleted = false;
    
    private List<User> tags = new ArrayList<>();

    public LocalTime time = LocalTime.now();
	public LocalDate date = LocalDate.now();
	
    public static int postIdCounter = 0; // To generate unique post IDs
    
    public Post(String content, int author, int privacySettings, List<User> tags) {
        this.content = content;
        this.author = author;
        this.privacy_settings = privacySettings;
        this.tags = tags;
        this.id = postIdCounter++;
    }

    public void addReaction(react reaction) {
        reactions.add(reaction);
    }

    public void addComment(comments comment) {
        comments.add(comment);
        // Add notification for the post author
        User postAuthor = User.registeredUsers.get(this.author);
        if (postAuthor.notifications == null) {
            postAuthor.notifications = new Notifications();
        }
        if (postAuthor.getId() != comment.getUserId()) {  // Don't notify if user comments on their own post
            postAuthor.notifications.addCommentNotification(
                User.registeredUsers.get(comment.getUserId()), 
                this
            );
            try {
                save.saveUsers(postAuthor);  // Save the user to persist the notification
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public List<react> getreactions() {
        return reactions;
    }
    
    public List<comments> getComments() {
        if (comments == null) {
            comments = new ArrayList<>();
        }
        return comments;
    }

    public String toString() {
        return content; 
    }
    
    public void share() {
        shareCount++;
    }

	public User getUser() {
		// Check if registeredUsers is initialized and not empty
		if (User.registeredUsers != null && !User.registeredUsers.isEmpty()) {
			// First try to find by ID match
			for (User user : User.registeredUsers) {
				if (user != null && user.getId() == this.author) {
					return user;
				}
			}
			
			// If not found by iteration, try direct access if index is valid
			if (this.author >= 0 && this.author < User.registeredUsers.size()) {
				User user = User.registeredUsers.get(this.author);
				if (user != null) {
					return user;
				}
			}
		}
		
		System.out.println("Warning: Could not find user with ID: " + this.author); // Debug info
		return null;
	}

    public void addMedia(String mediaPath) {
        mediaFiles.add(mediaPath);
    }

    public void editContent(String newContent) {
        this.content = newContent;
    }

    public void display(List<User> users) {
        System.out.println("Post ID: " + id);
        System.out.println("Author: " + users.get(author).getFullname());
        System.out.println("Content: " + content);
        System.out.println("Media: " + mediaFiles);
        System.out.println("Time: " + time);
        System.out.println("Date: " + date);
        System.out.printf("Total Reactions: %d\tComments: %d\tShares: %d%n", reactions.size(), comments.size(), shareCount);
        System.out.println("Reactions: " + reactions);
        System.out.println("Comments: ");
        for (comments comment : comments) {
            System.out.println(comment);
        }
        System.out.println("Privacy Settings: " + privacy_settings);
        System.out.println("Tags: " + tags);
        System.out.println("---");
    }

    public String getContent() {
        return content;
    }
    
    public int getName() {
    	return id;
    }
    
    public void editprivacy(int privacy_settings) {
    	this.privacy_settings = privacy_settings;
    }
    
  
    public void createPost(Post post, List<Post> posts, User user, List<User> users) {
	     try {
//	         Post post = new Post(content, user.id, privacy_settings, tags);
	         posts.add(post);
	         
	         try {
	 			save.savePost(post);
	 		} catch (IOException e) {
	 			// TODO Auto-generated catch block
	 			e.printStackTrace();
	 		}
	         
	         user.getPosts().add(post);
	         
	         
	         
	         ArrayList<Post> new_posts = new ArrayList<>();
	         new_posts.addAll(user.getPosts());
	         
	         user.setList(new_posts);
	         
	         
//	         user.friendsList.set(author, user)
//	         ArrayList<User> new_friends = new ArrayList<>();
//	         for(User friend: user.friendsList) {
//	        	 new_friends.add(friend.friendsList.set(friend.friendsList.indexOf(user), user));
//	         }
//	         
//	         user.friendsList.addAll(new_friends);
//	         
	         users.set(user.id, user);
	         
	         
//	         System.out.println("this is in createpost 1 " + user.friendsList);
//	         System.out.println("this users in createpost 1 " + users);
	         
	         for(User tag: post.tags) {
	        	 if (tag.notifications == null) {
	        		 tag.notifications = new Notifications();
	        	 }
	        	 tag.notifications.addTagNotification(user, post);
	        	 tag.taged_posts.add(post);
	        	 users.set(tag.id, tag);
	        	 
	        	 try {
	 	 			save.saveUsers(tag);
	 	 		} catch (IOException e) {
	 	 			// TODO Auto-generated catch block
	 	 			e.printStackTrace();
	 	 		}
	        	 
	         }
	         
	         
	         try {
	 			save.saveUsers(user);
	 		} catch (IOException e) {
	 			// TODO Auto-generated catch block
	 			e.printStackTrace();
	 		}
	         
	         System.out.println("Post created successfully.");
	     } catch (Exception e) {
	         System.out.println("Failed to create post: " + e.getMessage());
	     }
	 }

    
    public static int findPostIndexById(List<Post> list, int targetId) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id == targetId) {
                return i;
            }
        }
        return -1; // Return -1 if the object is not found
    }

	 public void editPost_final(User user, int postIndex, List<Post> posts, List<User> users) {
	    try (Scanner scanner = new Scanner(System.in)) {
	        String content = posts.get(postIndex).content;
	        int privacy = posts.get(postIndex).privacy_settings;
	        
	        while (true) {
	            System.out.println("What would you like to edit?");
	            System.out.println("1. Content");
	            System.out.println("2. Privacy Settings");
	            System.out.println("3. Save and Exit");
	            System.out.print("Choose an option: ");
	            
	            int choice = scanner.nextInt();
	            scanner.nextLine();

	            switch (choice) {
	                case 1:
	                    System.out.print("Enter new content: ");
	                    content = scanner.nextLine();
	                    break;
	                case 2:
	                    System.out.print("Enter new privacy (1 for Public, 2 for Friends): ");
	                    privacy = scanner.nextInt();
	                    break;
	                case 3:
	                    if (postIndex >= 0 && postIndex < user.getPosts().size()) {
	                        Post post = user.getPosts().get(postIndex);
	                        post.editContent(content);
	                        post.editprivacy(privacy);
	                        
	                        posts.set(post.id, post);       
	                        user.getPosts().set(user.getPosts().indexOf(post), post);
	                        
	                        // Save changes
	                        try {
	                            save.savePost(post);
	                            save.saveUsers(user);
	                        } catch (IOException e) {
	                            e.printStackTrace();
	                        }
	                        System.out.println("Post edited successfully.");
	                    }
	                    return;
	                default:
	                    System.out.println("Invalid choice. Please try again.");
	            }
	        }
	    }
	 }
	 
	 
	 public static void create_post(User F, Scanner scanner, List<User> users, List<Post> posts) {
		 System.out.print("Please enter the content for the post: ");
     	String content = scanner.nextLine();
     	System.out.print("Please enter you privacy level: (1,2): ");
     	int privacy = scanner.nextInt();
     	
     	System.out.print("Do you want to tag someone? 0/1: ");
     	int tag_q = scanner.nextInt();
     	List<User> tag = new ArrayList<>();
     	
     	if (tag_q == 1 && F.getfriendlist().size() > 0) {
     		boolean tag_t = true;
     		F.show_friends();
     		while(tag_t) {
     		if (F.getfriendlist().size() > 0) {
         		System.out.print("Please enter friend number: ");
         		int friend = scanner.nextInt();
         		if (tag.contains(F.friendsList.get(friend-1).id)){
         			System.out.println("You already added this user. ");
         		}
         		else {
         		tag.add(users.get(F.friendsList.get(friend-1).id));
         		}
         		
         		System.out.print("Do you want to add another? 0/1: ");
         		int tag_c = scanner.nextInt();
         		if (tag_c == 0) {
         			tag_t = false;
         		}
     		}
     		}
     	}

     	Post post = new Post(content, F.id, privacy, tag);
     	
     	post.createPost(post, posts, F, users);
     	
     	
//     	System.out.println("this is in createpost 2 " + F.friendsList);
//     	System.out.println("this users in createpost 2 " + users);
     	
	 }
	 
	 public static void Edit(User F, Scanner scanner, List<Post> posts, List<User> user) {

     	if (F.getPosts().size() > 0) {
     		System.out.println("This is your posts: ");
     		for(Post item: F.getPosts()) {
     			System.out.println("Post Id: " + item.id);
     			System.out.println("Content: " + item.content);
     			System.out.println("Privacy: " + item.privacy_settings);
     		}
     		
     		System.out.println("##################");
     		
     		System.out.print("Choose post id to edit: ");
     		int post_id = scanner.nextInt();
     		
     		posts.get(post_id).editPost_final(F, post_id, posts, user);
     		
     	}
     	else {
     		System.out.println("You don't have any posts. ");
     	}
     	
	 }
	 
	 
	 public static void Delete(User F, List<User> users) {
		 if (F.getPosts().size() > 0) {
     		System.out.println("This is your posts: ");
     		
     		for(Post item: F.getPosts()) {
     			item.display(users);
     		}
     		
     		
     		
     		System.out.println("##################");
     		
     	}
     	else {
     		System.out.println("You don't have any posts. ");
     	}
     	
	 }
	 
	 public void addReaction(int userId, react.ReactionType type) {
	     if (reactions.isEmpty()) {
	         reactions.add(new react());
	     }
	     react currentReact = reactions.get(0);
		 currentReact.addReaction(userId, type);
		 
		 // Add notification for the post author
		 User postAuthor = User.registeredUsers.get(this.author);
		 if (postAuthor.notifications == null) {
		     postAuthor.notifications = new Notifications();
		 }
		 if (postAuthor.getId() != userId) {  // Don't notify if user reacts to their own post
			 postAuthor.notifications.addReactionNotification(
				 User.registeredUsers.get(userId),
				 type,
				 "post"
			 );
			 try {
				 save.saveUsers(postAuthor);  // Save the user to persist the notification
			 } catch (IOException e) {
				 e.printStackTrace();
			 }
		 }
	 }

    public void setComments(ArrayList<comments> comments) {
        this.comments = comments;
    }

    public int getId() {
        return id;  // Use the existing id field instead of postId
    }
}
