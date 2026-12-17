package facebook;

import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;
import java.util.Scanner;
import java.io.IOException;

public class Requests implements Serializable {
	private static final long serialVersionUID = 1L;
        static User me;

        Requests(User me) {
            this.me= me;
        }

	// public String toString() {
        //     return me + ", " + receiver ;
        // }

        
      public void save_all(User receiver) {
    	try {
			save.saveUsers(receiver);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        try {
			save.saveUsers(me);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
        
    public void AddFriend(User user) throws foundException {
        // Validate request
        if (user == null || me == null) {
            throw new foundException("Invalid user");
        }
        
        if (user.getId() == me.getId()) {
            throw new foundException("You cannot send a friend request to yourself");
        }
        
        if (me.getfriendlist().contains(user) ||
            me.getPendingRequests().contains(user) ||
            me.getRequest_sent().contains(user)) {
            throw new foundException("You can't send a request to " + user.getUsername());
        }
        
        // Add request
        me.getRequest_sent().add(user);
		user.getPendingRequests().add(me);
        
        // Add notification only to receiver
//        if (receiver.notifications == null) {
//            receiver.notifications = new Notifications();
//        }
		user.notifications.addFriendRequest(me, user);

        save_all(user);
        System.out.println("Friend request sent to " + user.getUsername());
    }
    public void Friend_Suggestion(User user) {
        // Don't process if either user is null
        if (user == null || me == null) {
            return;
        }
        
        // Don't suggest if it's the same user
        if (user.getId() == me.getId()) {
            return;
        }
        
        // Get mutual friends
        ArrayList<User> mutuals = Mutual_Friends(user);
        
        // Only suggest if:
        // 1. Has mutual friends
        // 2. Not already friends
        // 3. No pending requests
        // 4. No requests sent
        // 5. Not already suggested
        if (!mutuals.isEmpty() && 
            !me.getfriendlist().contains(user) && 
            !me.getPendingRequests().contains(user) && 
            !me.getRequest_sent().contains(user) &&
            !me.getfriendsuggestions().contains(user)) {
            
            System.out.println("You have a new friend suggestion " + user.getUsername());
            
            // Add suggestion only for current user
            me.getfriendsuggestions().add(user);
            
            // Create notification
            if (me.notifications == null) {
                me.notifications = new Notifications();
            }
            
            // Add notification without calling Friend_Suggestion again
            String message = "You have a friend suggestion: " + user.getUsername();
            me.notifications.notifications.add(
                me.notifications.new Notification(message, "FRIEND_SUGGESTION", user)
            );
            
            // Save changes
            try {
                save.saveUsers(me);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    public ArrayList<User> Mutual_Friends(User user){
        ArrayList<User> mutuals=new ArrayList<User>();
        for(User user1 :me.getfriendlist()){
            for(User user2:user.getfriendlist()){
                if(user1.equals(user2))
                mutuals.add(user1);
            }
        }
        return mutuals;
    }   
        
    public void Accept_Request(User receiver) throws foundException{
            if(me.getPendingRequests().contains(receiver)){
            me.getfriendlist().add(receiver);
            me.getPendingRequests().remove(receiver);
            receiver.getfriendlist().add(me);
            receiver.getRequest_sent().remove(me);
            save_all(receiver);
            System.out.println("You are now friends with "+receiver.getUsername());
            return;
        }
        throw new foundException(receiver.getUsername()+" is not in your pending requests you can't accept the request ");
    }
    public void Remove_Friend(User receiver) throws foundException {
    
            if (me.getfriendlist().contains(receiver)){
            me.getfriendlist().remove(receiver);
            receiver.getfriendlist().remove(me);
            save_all(receiver);
            System.out.println("You removed "+receiver.getUsername() +" from your friends");}
            else
            throw new foundException("You can't remove "+receiver.getUsername()+" because the user is not your friend");
    }
    public void Remove_Request(User receiver) throws foundException{
        if (me.getPendingRequests().contains(receiver)){
        me.getPendingRequests().remove(receiver);
        receiver.getRequest_sent().remove(me);
        save_all(receiver);
            return;
        }
        else if (me.getRequest_sent().contains(receiver)){
            me.getRequest_sent().remove(receiver);
            receiver.getPendingRequests().remove(me);
            save_all(receiver);
            return;
        }
        else
        throw new foundException("no request sent ");
    }

  public int getName() {
		return me.id;
	}

public static void friends(User F, Scanner scanner, List<User> users, List<messenger> objects_messenger, int current_user, List<Post> posts) {
    while (true) {
        F.show_friends();
        System.out.println("1. Select friend");
        System.out.println("2. Back to menu");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();
        
        if (choice == 2) return;
        
        if (choice == 1 && F.getfriendlist().size() > 0) {
            System.out.print("Please enter friend number: ");
            int friend = scanner.nextInt();
            System.out.println("What do you want? ");
            System.out.println("1. Remove");
            System.out.println("2. See profile");
            System.out.println("3. Message");
            boolean restric = true;
            
            
            // users.get(F.friendsList.get(friend-1).id).restrictedUsers.contains(F)

            if(!F.restrictedUsers.contains(F.friendsList.get(friend-1))) {
                System.out.println("4. Restrict");
            }
            else {
                System.out.println("4. Unrestrict");
                restric = false;
            }
            System.out.print("Choose an option: ");
            
            int choice_01 = scanner.nextInt();
            
            switch (choice_01) {
            case 1:
                Requests req = new Requests(F);
                try {
                    req.Remove_Friend(users.get(F.friendsList.get(friend-1).id));
                } catch (foundException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                break;
            case 2:
                F.see_profile_users(F.friendsList.get(friend-1),F,users, posts);
                break;
            case 3:
                try {
                    objects_messenger = load.loadAllObjectsMessenger();
                } catch (ClassNotFoundException | IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                
                messenger.messenger_chat(current_user, F.friendsList.get(friend-1).id, objects_messenger); 
                break;
                
            case 4:
                if (restric) {
                    F.restrictedUsers.add(users.get(F.friendsList.get(friend-1).id));
                    users.set(F.id, F);
                }
                else {
                    F.restrictedUsers.remove(users.get(F.friendsList.get(friend-1).id));
                    users.set(F.id, F);
                }
                
                try {
                    save.saveUsers(F);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                
                break;
                
            default:
                break;
                
            }
        }
    }
}


public static void requests(User F, Scanner scanner, List<User> users) {
  F.show_pending();
	
	if (F.getPendingRequests().size() > 0) {
		Requests req = new Requests(F);
		System.out.println("Please enter request number: ");
		int request = scanner.nextInt();
		System.out.print("Do you want to Accept/Reject Friend Request? 1/0 : ");
		int acc = scanner.nextInt();
		if (acc == 1) {
			try {
				req.Accept_Request(users.get(F.getPendingRequests().get(request-1).id));
			} catch (foundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		else if (acc == 0) {
			try {
				req.Remove_Request(users.get(F.getPendingRequests().get(request-1).id));
			} catch (foundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		
	}
  
  }
  
}