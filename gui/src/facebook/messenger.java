package facebook;

import java.io.IOException;
import java.util.Scanner; 
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class messenger implements Serializable {
	private static final long serialVersionUID = 1L;
	public int user;
	int date;
	public int receiver;
	public int unreadMessages = 0;
	
	public String room_name;
	public ArrayList<message> messages = new ArrayList<>();
	public String msg;
	public String name;
	
	
	//list_of_friends
	
	
	public messenger(int user, int receiver) {
		this.user = user;
		this.receiver = receiver;
		this.room_name = this.user + "_" + this.receiver;
	}
	
	public void setUser(int current_user) {
		this.user = current_user;
	}
	
	public void receiver(int user_friend_id) {
		this.receiver = user_friend_id;
	}
	
	
	
	public void show_chat() {
		// Reset unread messages when chat is opened
		resetUnreadMessages();
		
		// Print chat header
		System.out.println("\nChat with: " + User.registeredUsers.get(receiver).getUsername());
		System.out.println("====================================");
		
		// Print previous chat messages with better formatting
		if (messages.isEmpty()) {
			System.out.println("No messages yet.");
		} else {
			for (message msg : messages) {
				String senderName = User.registeredUsers.get(msg.sender).getUsername();
				System.out.printf("[%s] %s: %s%n", 
					msg.time,
					senderName,
					msg.text
				);
			}
		}
		System.out.println("====================================");
		System.out.println("Type 'exit' to return to menu");
		System.out.println("====================================");
		
		try (Scanner input = new Scanner(System.in)) {
			do {
				System.out.print("Message: ");
				msg = input.nextLine();
				
				if (!msg.equalsIgnoreCase("exit") && !msg.trim().isEmpty()) {
					message m1 = new message(msg, user, receiver);
					messages.add(m1);
					
					// Send notification
					User sender = User.registeredUsers.get(user);
					User recipient = User.registeredUsers.get(receiver);
					if (recipient.notifications == null) {
						recipient.notifications = new Notifications();
					}
					recipient.notifications.addMessageNotification(sender, this, unreadMessages + 1);
					
					// Save the updated conversation
					try {
						save.saveMessenger(this);
						save.saveUsers(recipient);
					} catch (IOException e) {
						System.out.println("Error saving message: " + e.getMessage());
					}
					
					// Print the sent message immediately
					System.out.printf("[%s] %s: %s%n",
						m1.time,
						sender.getUsername(),
						m1.text
					);
				}
			} while (!msg.equalsIgnoreCase("exit"));
		}
	}
	
	public static void messenger_chat(int current_user, int user_friend_id, List<messenger> objects_messenger) {
		messenger currentChat = null;
		
		// Find existing chat or create new one
		for (messenger chat : objects_messenger) {
			if ((chat.user == current_user && chat.receiver == user_friend_id) ||
				(chat.receiver == current_user && chat.user == user_friend_id)) {
				currentChat = chat;
				break;
			}
		}
		
		if (currentChat == null) {
			currentChat = new messenger(current_user, user_friend_id);
			objects_messenger.add(currentChat);
		}
		
		// Ensure correct user is set as current user
		currentChat.setUser(current_user);
		currentChat.receiver(user_friend_id);
		
		// Show the chat
		currentChat.show_chat();
		
		// Save the updated chat
		try {
			save.saveMessenger(currentChat);
		} catch (IOException e) {
			System.out.println("Error saving chat: " + e.getMessage());
		}
	}
	
	public static void run(User F, Scanner scanner, List<messenger> objects_messenger) {
		while (true) {
			System.out.println("\nMessenger Menu:");
			System.out.println("1. View Friends List");
			System.out.println("2. Back to Main Menu");
			System.out.print("Choose an option: ");
			
			try {
				String choice = scanner.nextLine().trim();
				
				if (choice.equals("2")) {
					return;
				}
				
				if (choice.equals("1")) {
					F.show_friends();
					if (F.getfriendlist().size() > 0) {
						System.out.print("Enter friend number (or 0 to go back): ");
						String friendChoice = scanner.nextLine().trim();
						
						if (friendChoice.equals("0")) {
							continue;
						}
						
						try {
							int friendNum = Integer.parseInt(friendChoice);
							if (friendNum > 0 && friendNum <= F.friendsList.size()) {
								try {
									objects_messenger = load.loadAllObjectsMessenger();
								} catch (ClassNotFoundException | IOException e) {
									System.out.println("Error loading messages: " + e.getMessage());
								}
								
								messenger_chat(F.id, F.friendsList.get(friendNum-1).id, objects_messenger);
							} else {
								System.out.println("Invalid friend number.");
							}
						} catch (NumberFormatException e) {
							System.out.println("Please enter a valid number.");
						}
					}
				} else {
					System.out.println("Invalid option. Please try again.");
				}
			} catch (Exception e) {
				System.out.println("An error occurred. Please try again.");
				scanner.nextLine(); // Clear the scanner buffer
			}
		}
	}
	
	public void resetUnreadMessages() {
		unreadMessages = 0;
	}
	
	public String getName() {
		return room_name;
	}
}
