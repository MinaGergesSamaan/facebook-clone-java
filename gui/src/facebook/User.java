package facebook;

import java.util.ArrayList;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import java.io.IOException;
import java.io.Serializable;
import java.sql.Date;
import java.time.MonthDay;
import java.util.regex.Pattern;
import java.util.Collections;

// User class to hold user information
public class User implements Serializable {
    private static final long serialVersionUID = 1L; // Recommended for Serializable classes
    public String username;
    public String password;
    public String fullname;
    public String email;
    public String mobile;
    public Date Birth_date;

    public String gender;

    public int id;

    public ArrayList<User> RequestSent = new ArrayList<>();
    public ArrayList<User> friendsList = new ArrayList<>();
    public ArrayList<User> pendingRequests = new ArrayList<>();
    public ArrayList<User> restrictedUsers = new ArrayList<>();

    ArrayList<Post> likedposts = new ArrayList<>();


    ArrayList<User> friend_suggestions;
    public List<Post> posts = new ArrayList<>();

    ArrayList<Post> taged_posts = new ArrayList<>();

    public static List<User> registeredUsers = new ArrayList<>();

    public static List<User> users_sat = new ArrayList<>();

    public static int userIdCounter = 0; // To generate unique user IDs
    public Notifications notifications = new Notifications();

    public User(String username, String password, String fullname, String email, String mobile, Date Birth_date) {
        this.username = username;
        this.password = password;
        this.fullname = fullname;
        this.email = email;
        this.mobile = mobile;
        this.Birth_date = Birth_date;  // Make sure birth date is properly set
        this.friendsList = new ArrayList<>();
        this.pendingRequests = new ArrayList<>();
        this.friend_suggestions = new ArrayList<>();
        this.taged_posts = new ArrayList<>();
        this.likedposts = new ArrayList<>();
        this.RequestSent = new ArrayList<>();
        this.id = userIdCounter++;
        this.notifications = new Notifications();
    }

    public User(String username, String password, String fullname, String email, String mobile, int Birth_date) {
        this.username = username;
        this.password = password;
        this.fullname = fullname;
        this.email = email;
        this.mobile = mobile;
        friendsList = new ArrayList<>();
        pendingRequests = new ArrayList<>();
        RequestSent = new ArrayList<>();
        friend_suggestions = new ArrayList<>();
        taged_posts = new ArrayList<>();
        this.id = userIdCounter++; // Assign a unique ID and increment the counter
        this.notifications = new Notifications();
    }

    public User() {

    }

    public ArrayList<User> getfriendlist() {
        return friendsList;
    }

    public ArrayList<User> getRequest_sent() {
        return RequestSent;
    }

    public ArrayList<User> getfriendsuggestions() {
        return friend_suggestions;
    }

    public ArrayList<User> show_friends() {
        ArrayList<User> friends = new ArrayList<>();
        if (getfriendlist().size() > 0) {
            System.out.println("This is your friends list: ");
            int i = 1;
            for (User item : getfriendlist()) {
                System.out.println(i + ". " + item.fullname);
                friends.add(item);
                i++;
            }
        } else {
            System.out.println("You don't have any friends");
        }

        System.out.println("###########################################################");

        return friends;
    }

    public ArrayList<User> getPendingRequests() {
        return pendingRequests;
    }//Hana


    public ArrayList<User> show_pending() {
        ArrayList<User> pending_req = new ArrayList<>();
        if (getPendingRequests().size() > 0) {
            System.out.println("This is your pending friends list: ");
            int i = 1;
            for(User item: getPendingRequests()) {
                System.out.println(i + ". " + item.fullname);
                pending_req.add(item);
                i++;
            }
        } else {
            System.out.println("You don't have any requests");
        }
        
        System.out.println("###########################################################");
        
        try {
            save.saveUsers(this);
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return pending_req;
    }


    public List<User> getRestricted() {
        return restrictedUsers;
    }

    public void see_profile_users(User user_show, User Loggedin_user, List<User> users, List<Post> posts) {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println("\nProfile View Options:");
                System.out.println("1. Info");
                System.out.println("2. Posts");
                System.out.println("3. Friends");
                System.out.println("4. Back");
                System.out.print("Choose an option: ");
                
                int choice = scanner.nextInt();
                scanner.nextLine();
                
                switch (choice) {
                    case 1:
                        System.out.println("\nUser Information:");
                        System.out.println("Username: " + user_show.getUsername());
                        System.out.println("User Full name: " + user_show.getFullname());
                        System.out.println("User email: " + user_show.getEmail());
                        System.out.println("User Mobile number: " + user_show.getMobile());
                        System.out.println("User Birthday: " + user_show.getBirth_date());
                        System.out.println("User Gender: " + user_show.gender);
                        break;
                        
                    case 2:
                        System.out.println("\nUser Posts:");
                        if (user_show.getfriendlist().contains(Loggedin_user)) {
                            if (!(user_show.getRestricted().contains(Loggedin_user))) {
                                for (Post post : users.get(users.indexOf(user_show)).getPosts()) {
                                    post.display(users);
                                }
                            }
                        } else {
                            for (Post post : users.get(users.indexOf(user_show)).getPosts()) {
                                if (post.privacy_settings == 1) {
                                    post.display(users);
                                }
                            }
                        }
                        break;
                        
                    case 3:
                        System.out.println("\nUser Friends:");
                        user_show.show_friends();
                        break;
                        
                    case 4:
                        return;
                }
            }
        }
    }


    public static int findUserIndexById(List<User> list, int targetId) {
        for (int i = 0; i < list.size(); i++)
            if (list.get(i).getId() == targetId) {
                int i1 = i;
                return i1;
            }
        return -1; // Return -1 if the object is not found
    }
    public void display_common_posts(User user_show,User Loggedin_user,List<User> users, List<Post> posts){
        	for(Post post:users.get(users.indexOf(Loggedin_user)).get_taged_posts()) {

        		for(Post post_user_show : user_show.get_taged_posts()) {
        		if(post_user_show.id == post.id) {

        			post.display(users);
        		}
		        }
        	}
        }

    
    public List<Post> get_taged_posts(){
    	return taged_posts;
    }
    
    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getFullname() {
        return fullname;
    }

    public String getEmail() {
        return email;
    }

    public String getMobile() {
        return mobile;
    }

    public Date getBirth_date() {
        return Birth_date;
    }

    public int getId() {
        return id;
    }

    public static List<User> getRegisteredUsers() {
        return registeredUsers;
    }

    public static int getUserIdCounter() {
        return userIdCounter;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public void setBirth_date(Date birth_date) {
        Birth_date = birth_date;
    }

    public void setId(int id) {
        this.id = id;
    }

    public List<Post> getPosts() {
        return posts;
    }
    
   
    
    public int getName() {
    	return id;
    }
    
    public static void setRegisteredUsers(List<User> registeredUsers) {
        User.registeredUsers = registeredUsers;
    }

    public void setList(ArrayList<Post> newList) {
        this.posts = newList;
    }
    
    public static void setUserIdCounter(int userIdCounter) {
        User.userIdCounter = userIdCounter;
    }
    
    
    public String toString() {
        return fullname ;
    }
    

    // Method to validate password
    public static boolean isValidPassword(String password) {
        // Check for at least 8 characters, 1 uppercase letter, 1 digit, and 1 special character
        String passwordPattern = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$";
        return Pattern.matches(passwordPattern, password);
    }

    // Method to validate email
    public static boolean isValidEmail(String email) {
        // Check for a valid email format
        String emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.com$";
        return Pattern.matches(emailPattern, email);
    }

    // Method to validate mobile number
    public static boolean isValidMobile(String mobile) {
        // Check for exactly 11 digits
        return mobile.matches("\\d{11}");
    }
    
    
    public void showProfile() {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("User  Profile:");
            System.out.println("Username: " + username);
            System.out.println("Full Name: " + fullname);
            System.out.println("Email: " + email);
            System.out.println("Mobile: " + mobile);
            System.out.println("Birth Date: " + Birth_date);
            System.out.println("Gender: " + gender);
            
            System.out.println("\nWould you like to edit your profile? (yes/no)");
            String choice = scanner.nextLine();
            if (choice.equalsIgnoreCase("yes")) {
                editProfile();
            } else {
                System.out.println("Exiting profile view.");
            }
        }
    }
    
    
    public void editProfile() {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("What would you like to edit?");
            System.out.println("1. Full Name");
            System.out.println("2. Email");
            System.out.println("3. Mobile");
            System.out.println("4. Birth Date");
            System.out.println("5. Gender");
            System.out.println("6. Exit");

            while (true) {
                System.out.print("Enter the number of the attribute you want to edit (1-6): ");
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline

                switch (choice) {
                    case 1:
                        System.out.print("Enter new Full Name: ");
                        fullname = scanner.nextLine();
                        break;
                    case 2:
                        System.out.print("Enter new Email: ");
                        String newEmail = scanner.nextLine();
                        if (isValidEmail(newEmail)) {
                            email = newEmail;
                        } else {
                            System.out.println("Invalid email format.");
                        }
                        break;
                    case 3:
                        System.out.print("Enter new Mobile: ");
                        String newMobile = scanner.nextLine();
                        if (isValidMobile(newMobile)) {
                            mobile = newMobile;
                        } else {
                            System.out.println("Mobile number must be exactly 11 digits.");
                        }
                        break;
                    case 4:
                        System.out.print("Enter new Birth Date (yyyy-mm-dd): ");
                        String birthDateString = scanner.nextLine();
                        try {
                            Birth_date = Date.valueOf(birthDateString);
                        } catch (IllegalArgumentException e) {
                            System.out.println("Invalid date format.");
                        }
                        break;
                    case 5:
                        System.out.print("Enter new Gender (Male/Female): ");
                        String newGender = scanner.nextLine();
                        if (newGender.equalsIgnoreCase("Male") || newGender.equalsIgnoreCase("Female")) {
                            gender = newGender;
                        } else {
                            System.out.println("Please enter a valid gender (Male or Female).");
                        }
                        break;
                    case 6:
                        System.out.println("Exiting profile edit.");
                        return; // Exit the method
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
                System.out.println("Profile updated successfully!");
                
            }
        }
    }
    
    
    public static void Register() {
        try (Scanner scanner = new Scanner(System.in)) {
            // Username validation
            String regUsername;
            while (true) {
                System.out.print("Enter username (at least 8 characters): ");
                regUsername = scanner.nextLine();
                if (regUsername.length() >= 8) {
                    break;
                }
                System.out.println("Username must be at least 8 characters long.");
            }

            // Check if the username is already taken
            for (User user : registeredUsers) {
                if (user.getUsername().equals(regUsername)) {
                    System.out.println("Username already exists. Please try a different username.");
                    return;
                }
            }

            // Password validation
            String regPassword;
            while (true) {
                System.out.print("Enter password (at least 8 characters, 1 capital letter, 1 number, 1 symbol): ");
                regPassword = scanner.nextLine();
                if (isValidPassword(regPassword)) {
                    break;
                }
                System.out.println("Password must be at least 8 characters long and contain a capital letter, a number, and a symbol.");
            }

            // Confirm password
            while (true) {
                System.out.print("Confirm password: ");
                String confirmPassword = scanner.nextLine();
                if (regPassword.equals(confirmPassword)) {
                    break;
                }
                System.out.println("Passwords do not match. Please try again.");
            }

            System.out.print("Enter fullname: ");
            String regFullname = scanner.nextLine();

            // Email validation
            String regEmail;
            while (true) {
                System.out.print("Enter email (must contain '@' and end with '.com'): ");
                regEmail = scanner.nextLine();
                if (isValidEmail(regEmail)) {
                    break;
                }
                System.out.println("Invalid email format. Please try again.");
            }

            // Mobile validation
            String regMobile;
            while (true) {
                System.out.print("Enter mobile (11 digits): ");
                regMobile = scanner.nextLine();
                if (isValidMobile(regMobile)) {
                    break;
                }
                System.out.println("Mobile number must be exactly 11 digits.");
            }

            // Gender input
            String regGender;
            while (true) {
                System.out.print("Enter gender (Male/Female): ");
                regGender = scanner.nextLine();
                if (regGender.equalsIgnoreCase("Male") || 
                    regGender.equalsIgnoreCase("Female")) {
                    break;
                }
                System.out.println("Please enter a valid gender (Male or Female).");
            }

            // Birth date input with validation
            Date regBirthDate;
            while (true) {
                try {
                    System.out.print("Enter birth date (yyyy-mm-dd): ");
                    String birthDateString = scanner.nextLine();
                    // Convert to SQL Date
                    regBirthDate = Date.valueOf(birthDateString);
                    // Validate that the date is not in the future
                    if (regBirthDate.after(new Date(System.currentTimeMillis()))) {
                        System.out.println("Birth date cannot be in the future. Please try again.");
                        continue;
                    }
                    break;
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid date format. Please use yyyy-mm-dd format (e.g., 1990-12-31)");
                }
            }

            // Create a new user with all attributes
            User newUser = new User(regUsername, regPassword, regFullname, regEmail, regMobile, regBirthDate);
            newUser.gender = regGender;  // Set the gender
            newUser.Birth_date = regBirthDate;  // Ensure birth date is set

            try {
                save.saveUsers(newUser);
            } catch (IOException e) {
                e.printStackTrace();
            }

            registeredUsers.add(newUser);
            System.out.println("Registration successful! Your user ID is: " + newUser.getId());
        }
    }
    
    
public static int Log_in(){
    try (Scanner scanner = new Scanner(System.in)) {
        System.out.print("Enter username or email: ");
        String loginUsername = scanner.nextLine();
//    String loginEmail = scanner.nextLine();
        System.out.print("Enter password: ");
        String loginPassword = scanner.nextLine();

        // Check if the user exists and the password matches
        int i = 0;
        for (User  user : registeredUsers) {
            if ((user.getUsername().equals(loginUsername) && user.getPassword().equals(loginPassword))||(user.getEmail().equals(loginUsername) && user.getPassword().equals(loginPassword))) {
                System.out.println("Login successful! Welcome, " + user.getFullname() + "!");
                
                return i; // Exit the method if login is successful
            }
            i++;
        }
    }
    System.out.println("Invalid username or password. Please try again.");
	return -1;
}

public boolean equals(Object obj) {
    User otherUser = (User) obj;
    if(this.id == otherUser.id){
    
    return true;
    } else{
    return false;
    }
    }




public static int login_register(Scanner scanner) {
    boolean running = true;
    int current_user = -1;
    
    while (running) {
        System.out.println("\nWelcome to Facebook");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
        System.out.print("Choose an option: ");
        
        try {
            String input = scanner.nextLine().trim();
            int choice;
            
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number (1-3).");
                continue;
            }
            
            switch (choice) {
                case 2: // Register
                    User.Register();
                    current_user = User.registeredUsers.get(User.registeredUsers.size() - 1).id;
                    running = false;
                    break;

                case 1: // Login
                    int id = User.Log_in();
                    current_user = id;
                    if (id != -1) {
                        running = false;
                    }
                    break;

                case 3: // Exit
                    System.out.println("Exiting the system. Goodbye!");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice. Please enter 1, 2, or 3.");
            }
        } catch (Exception e) {
            System.out.println("An error occurred. Please try again.");
            scanner.nextLine(); // Clear the scanner buffer
        }
    }
    return current_user;
}


public static void Birthdays(User currentUser) {
    try (Scanner scanner = new Scanner(System.in)) {
        boolean viewing = true;
        
        while (viewing) {
            System.out.println("\nBirthday Options:");
            System.out.println("1. View Today's Birthdays");
            System.out.println("2. View All Friends' Birthdays");
            System.out.println("3. Back to Main Menu");
            System.out.print("Choose an option: ");
            
            try {
                String choice = scanner.nextLine().trim();
                
                switch (choice) {
                    case "1":
                        showTodaysBirthdays(currentUser);
                        break;
                        
                    case "2":
                        showAllBirthdays(currentUser);
                        break;
                        
                    case "3":
                        viewing = false;
                        break;
                        
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("An error occurred. Please try again.");
            }
        }
    }
}

private static void showTodaysBirthdays(User currentUser) {
    LocalDate today = LocalDate.now();
    System.out.println("\nToday's Birthdays:");
    System.out.println("==================");
    
    boolean foundBirthday = false;
    for (User friend : currentUser.friendsList) {
        if (friend.Birth_date == null) {
            continue;
        }
        
        try {
            LocalDate birthDate = friend.Birth_date.toLocalDate();
            
            if (MonthDay.from(today).equals(MonthDay.from(birthDate))) {
                System.out.println("🎂 " + friend.fullname);
                foundBirthday = true;
                if (currentUser.notifications == null) {
                    currentUser.notifications = new Notifications();
                }
                currentUser.notifications.addBirthdayNotification(friend);
            }
        } catch (Exception e) {
            System.out.println("Warning: Could not check birthday for " + friend.fullname);
        }
    }
    
    if (!foundBirthday) {
        System.out.println("No birthdays today!");
    }
    
    try {
        save.saveUsers(currentUser);
    } catch (IOException e) {
        e.printStackTrace();
    }
}

private static void showAllBirthdays(User currentUser) {
    System.out.println("\nAll Friends' Birthdays:");
    System.out.println("=====================");
    
    // Create a list to store friend-birthday pairs
    List<FriendBirthday> birthdays = new ArrayList<>();
    
    for (User friend : currentUser.friendsList) {
        if (friend.Birth_date == null) {
            continue;
        }
        
        try {
            LocalDate birthDate = friend.Birth_date.toLocalDate();
            birthdays.add(new FriendBirthday(friend, birthDate));
        } catch (Exception e) {
            System.out.println("Warning: Could not load birthday for " + friend.fullname);
        }
    }
    
    // Sort birthdays by month and day
    Collections.sort(birthdays);
    
    // Display birthdays
    if (birthdays.isEmpty()) {
        System.out.println("No birthdays available.");
    } else {
        LocalDate today = LocalDate.now();
        for (FriendBirthday fb : birthdays) {
            String marker = "";
            if (MonthDay.from(today).equals(MonthDay.from(fb.birthDate))) {
                marker = "🎂 ";
            }
            System.out.printf("%s%s: %s %d%n", 
                marker,
                fb.friend.fullname,
                fb.birthDate.getMonth(),
                fb.birthDate.getDayOfMonth()
            );
        }
    }
}

// Helper class to sort birthdays
private static class FriendBirthday implements Comparable<FriendBirthday> {
    User friend;
    LocalDate birthDate;
    
    FriendBirthday(User friend, LocalDate birthDate) {
        this.friend = friend;
        this.birthDate = birthDate;
    }
    
    @Override
    public int compareTo(FriendBirthday other) {
        MonthDay thisDay = MonthDay.from(this.birthDate);
        MonthDay otherDay = MonthDay.from(other.birthDate);
        return thisDay.compareTo(otherDay);
    }
}

public static void Profile(User F) {
	F.showProfile();
	try {
		save.saveUsers(F);
	} catch (IOException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}
}

public Notifications getNotifications() {
    return notifications;
}

public static void showLikedPosts(User currentUser, List<User> users) {
    System.out.println("\nPosts You've Reacted To:");
    System.out.println("=======================");
    
    boolean foundPosts = false;
    for (User user : users) {
        for (Post post : user.getPosts()) {
            if (!post.reactions.isEmpty()) {
                for (react reaction : post.reactions) {
                    if (reaction.getUserIds().contains(currentUser.getId())) {
                        foundPosts = true;
                        System.out.println("\n>>> Post ID: " + post.id + " <<<");
                        System.out.println("Author: " + users.get(post.author).getFullname());
                        System.out.println("Your reaction: " + reaction.getUserReaction(currentUser.getId()).getEmoji());
                        post.display(users);
                        System.out.println("-----------------------------------");
                    }
                }
            }
        }
    }
    
    if (!foundPosts) {
        System.out.println("You haven't reacted to any posts yet.");
    }
}

}