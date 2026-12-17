package facebook;

import java.io.IOException;
import java.util.*;

public class Feed {
	 // this is still not finished
	 public static void displayAllPosts(List<Post> posts, User user, List<User> users) {
	 	System.out.println("This is your feed: ");
	 	System.out.println("===================");

	 	ArrayList<Post> union = new ArrayList<>();

	 	// Collect posts from friends
	 	for (User friend: users.get(users.indexOf(user)).friendsList) {
	 		if(!(friend.restrictedUsers.contains(user))) {
	 			union.addAll(users.get(users.indexOf(friend)).getPosts());
	 		} else {
	 			for (Post post:users.get(users.indexOf(friend)).getPosts()) {
	 				if(post.privacy_settings == 1) {
	 					union.add(post);
	 				}
	 			}
	 		}
	 	}

	 	// Sort posts by time (newest first)
	 	Collections.sort(union, (e1, e2) -> e2.time.compareTo(e1.time));

	 	// Display all posts
	 	System.out.println("\nAvailable Posts:");
	 	System.out.println("================");
	 	for (Post post : union) {
	 		if(!(users.get(post.author)).restrictedUsers.contains(user)) {
	 			if (user.friendsList.contains(users.get(post.author)) && !post.is_post_deleted) {
	 				System.out.println("\n>>> Post ID: " + post.id + " <<<");
	 				post.display(users);
	 			}
	 		}
	 	}

	 	// Post interaction menu
	 	System.out.println("\n===================");
	 	try (Scanner scanner = new Scanner(System.in)) {
	 		System.out.print("Enter post ID to interact with (or -1 to exit): ");
	 		int postId = scanner.nextInt();

	 		if (postId > -1 && postId < posts.size()) {
	 			Post selectedPost = posts.get(postId);
	 			handlePostInteraction(selectedPost, user, users, posts);
	 		}
	 	}
	 }

	 public static void handleReaction(Post post, User user) {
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
	        react.ReactionType type = react.ReactionType.LIKE;
	        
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
	        
	        post.addReaction(user.getId(), type);
	    }
	    try {
	        save.savePost(post);
	        save.saveUsers(User.registeredUsers.get(post.author));
	    } catch (IOException e) {
	        e.printStackTrace();
	    }
	}

	public static void handlePostInteraction(Post post, User user, List<User> users, List<Post> posts) {
	    try (Scanner scanner = new Scanner(System.in)) {
	        while (true) {
	            System.out.println("\nPost Interaction Menu:");
	            System.out.println("1. Comment Section");
	            System.out.println("2. Reactions");
	            System.out.println("3. Share Post");
	            System.out.println("4. Back to Feed");
	            
	            int choice = scanner.nextInt();
	            scanner.nextLine();
	            
	            switch (choice) {
	                case 1:
	                    handleCommentSection(post, user, users);
	                    break;
	                case 2:
	                    handleReactions(post, user, users);
	                    break;
	                case 3:
	                    handleShare(post, user, users);
	                    break;
	                case 4:
	                    return;
	            }
	        }
	    }
	}

	public static void handleCommentSection(Post post, User user, List<User> users) {
	    try (Scanner scanner = new Scanner(System.in)) {
	        while (true) {
	            System.out.println("\nComment Section:");
	            System.out.println("1. Show Comment List");
	            System.out.println("2. Add New Comment");
	            System.out.println("3. Back");
	            
	            int choice = scanner.nextInt();
	            scanner.nextLine();
	            
	            switch (choice) {
	                case 1:
	                    showCommentList(post, user, users);
	                    break;
	                case 2:
	                    System.out.print("Enter your comment: ");
	                    String commentText = scanner.nextLine();
	                    comments comment = new comments(user.getUsername(), user.getId(), commentText);
	                    post.addComment(comment);
	                    try {
	                        save.savePost(post);
	                    } catch (IOException e) {
	                        e.printStackTrace();
	                    }
	                    break;
	                case 3:
	                    return;
	            }
	        }
	    }
	}

	private static void showCommentList(Post post, User user, List<User> users) {
	    try (Scanner scanner = new Scanner(System.in)) {
	        List<comments> commentsList = post.getComments();
	        while (true) {
	            // Display all comments with their IDs
	            System.out.println("\nComments List:");
	            if (commentsList.isEmpty()) {
	                System.out.println("No comments yet");
	                System.out.println("-------------------");
	            } else {
	                for (int i = 0; i < commentsList.size(); i++) {
	                    comments comment = commentsList.get(i);
	                    System.out.println("Comment ID " + i + ":");
	                    System.out.println(comment.toString());
	                    
	                    // Display replies under each comment
	                    List<comments> replies = comment.getReplies();
	                    if (!replies.isEmpty()) {
	                        System.out.println("Replies:");
	                        for (int j = 0; j < replies.size(); j++) {
	                            System.out.println("   " + replies.get(j).toString());
	                        }
	                    }
	                    System.out.println("-------------------");
	                }
	            }
	            
	            System.out.println("\n1. Reply to Comment");
	            System.out.println("2. React to Comment");
	            System.out.println("3. Back");
	            System.out.print("Choose an option: ");
	            
	            int choice = scanner.nextInt();
	            scanner.nextLine();
	            
	            if (choice == 3) return;
	            
	            if (commentsList.isEmpty()) {
	                System.out.println("No comments to interact with yet.");
	                return;
	            }
	            
	            System.out.print("Enter comment ID: ");
	            int commentId = scanner.nextInt();
	            scanner.nextLine();
	            
	            if (commentId >= 0 && commentId < commentsList.size()) {
	                comments selectedComment = commentsList.get(commentId);
	                
	                switch (choice) {
	                    case 1: // Reply
	                        System.out.print("Enter your reply: ");
	                        String replyText = scanner.nextLine();
	                        comments reply = new comments(user.getUsername(), user.getId(), replyText);
	                        selectedComment.getReplies().add(reply);
	                        
	                        // Add notification
	                        User commentAuthor = User.registeredUsers.get(selectedComment.getUserId());
	                        if (commentAuthor.notifications == null) {
	                            commentAuthor.notifications = new Notifications();
	                        }
	                        commentAuthor.notifications.addReplyNotification(user, selectedComment, false);
	                        
	                        try {
	                            save.savePost(post);
	                            save.saveUsers(commentAuthor);
	                        } catch (IOException e) {
	                            e.printStackTrace();
	                        }
	                        break;
	                        
	                    case 2: // React
	                        System.out.println("Choose reaction type:");
	                        System.out.println("1. 👍 LIKE");
	                        System.out.println("2. 😂 LAUGH");
	                        System.out.println("3. ❤️ LOVE");
	                        System.out.println("4. 😡 ANGRY");
	                        System.out.println("5. 😮 WOW");
	                        System.out.println("6. 🤗 CARE");
	                        System.out.println("7. 😢 SAD");
	                        
	                        int reactionType = scanner.nextInt();
	                        String reaction = "";
	                        
	                        switch (reactionType) {
	                            case 1: reaction = "👍"; break;
	                            case 2: reaction = "😂"; break;
	                            case 3: reaction = "❤️"; break;
	                            case 4: reaction = "😡"; break;
	                            case 5: reaction = "😮"; break;
	                            case 6: reaction = "🤗"; break;
	                            case 7: reaction = "😢"; break;
	                            default: reaction = "👍"; break;
	                        }
	                        
	                        selectedComment.addReaction(reaction);
	                        
	                        // Add notification
	                        commentAuthor = User.registeredUsers.get(selectedComment.getUserId());
	                        if (commentAuthor.notifications == null) {
	                            commentAuthor.notifications = new Notifications();
	                        }
	                        commentAuthor.notifications.addReactionNotification(
	                            user, 
	                            react.ReactionType.valueOf(reaction), 
	                            "comment"
	                        );
	                        
	                        try {
	                            save.savePost(post);
	                            save.saveUsers(commentAuthor);
	                        } catch (IOException e) {
	                            e.printStackTrace();
	                        }
	                        break;
	                }
	            } else {
	                System.out.println("Invalid comment ID");
	            }
	        }
	    }
	}

	private static void handleReactions(Post post, User user, List<User> users) {
	    try (Scanner scanner = new Scanner(System.in)) {
	        while (true) {
	            System.out.println("\nReactions Menu:");
	            System.out.println("1. React to Post");
	            System.out.println("2. View Reaction List");
	            System.out.println("3. Back");
	            
	            int choice = scanner.nextInt();
	            
	            switch (choice) {
	                case 1:
	                    handleReaction(post, user);
	                    break;
	                case 2:
	                    displayReactionList(post, users);
	                    break;
	                case 3:
	                    return;
	            }
	        }
	    }
	}

	public static void displayReactionList(Post post, List<User> users) {
	    System.out.println("\nReaction List:");
	    if (post.reactions.isEmpty()) {
	        System.out.println("No reactions yet");
	        return;
	    }
	    
	    for (int i = 0; i < post.reactions.size(); i++) {
	        react currentReact = post.reactions.get(i);
	        if (currentReact.getUserIds().isEmpty()) {
	            System.out.println("No reactions yet");
	            return;
	        }
	        for (int j = 0; j < currentReact.getUserIds().size(); j++) {
	            int userId = currentReact.getUserIds().get(j);
	            react.ReactionType type = currentReact.getReactions().get(j);
	            User reactUser = users.get(userId);
	            System.out.println(reactUser.getUsername() + ": " + type.getEmoji());
	        }
	    }
	}

	public static void handleShare(Post post, User user, List<User> users) {
	    post.shareCount++;
	    System.out.println("Post shared successfully!");
	    try {
	        save.savePost(post);
	    } catch (IOException e) {
	        e.printStackTrace();
	    }
	}
}
