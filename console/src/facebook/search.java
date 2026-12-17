package facebook;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.Scanner;

public class search {
    private List<String> data;
    private String inputElement; // Placeholder for input element
    private String resultsElement; // Placeholder for results element

    public search(List<String> data) {
        this.data = data;
        this.inputElement = "search-input"; // Placeholder for input element ID
        this.resultsElement = "results"; // Placeholder for results element ID
    }

    // Determines the type of search based on the query
    private String determineSearchType(String query) {
        query = query.trim();
        if (query.startsWith("@")) {
            return "username";
        } else if (query.startsWith("#")) {
            return "hashtag";
        } else {
            return "post";
        }
    }

    // Filters the data based on the input value and search type
    private List<String> filterData(String query, String searchType) {
        List<String> filteredData = new ArrayList<>();
        for (String item : data) {
            if (searchType.equals("username") && item.toLowerCase().contains(query.toLowerCase()) && item.startsWith("@")) {
                filteredData.add(item);
            } else if (searchType.equals("hashtag") && item.toLowerCase().contains(query.toLowerCase()) && item.startsWith("#")) {
                filteredData.add(item);
            } else if (searchType.equals("post") && item.toLowerCase().contains(query.toLowerCase())) {
                filteredData.add(item);
            }
        }
        return filteredData;
    }

    // Updates the results displayed (simulated)
    private int updateResults(List<String> filteredData, List<User> users) {
        // Simulated output
        if (filteredData.isEmpty()) {
            System.out.println("No results found");
            return -1;
        }

        for (String item : filteredData) {
            System.out.println(item); // Simulated result display
            if (item.startsWith("@")) {
            	String username = item.substring(1);
            	for (User use:users) {
            	if(use.username.equals(username)) {
            		return use.id;
            	}
            		
            	}
//            	return 1;
            }
        }
		return -1;
    }

    
    
    public static <T> List<T> search_new(List<T> items, Predicate<T> predicate) {
        List<T> results = new ArrayList<>();
        for (T item : items) {
            if (predicate.test(item)) {
                results.add(item);
            }
        }
        return results;
    }
    
    
    
    // Handles the search functionality (simulated)
    public int handleSearch(String query, List<User> users) {
        String searchType = determineSearchType(query); // Determine search type
        List<String> filteredData = filterData(query, searchType); // Filter data based on type
        return updateResults(filteredData, users); // Update results
    }
    
    
    public static void Search(User F, Scanner scanner, List<User> users, List<messenger> objects_messenger, int current_user, List<Post> posts) {
        boolean searching = true;
        while (searching) {
            // Initialize the search bar
            List<String> sampleData = new ArrayList<>();
            for(User ser:users) {
                sampleData.add("@"+ser.username);
            }
            search searchBar = new search(sampleData);
                    
            System.out.println("\nSearch Options:");
            System.out.println("1. Search for user");
            System.out.println("2. Back to main menu");
            System.out.print("Choose an option: ");
            
            try {
                String choice = scanner.nextLine().trim();
                if (choice.equals("2")) {
                    return;
                }
                
                if (choice.equals("1")) {
                    System.out.print("Search: ");
                    String userInput = scanner.nextLine().trim();
                    int result = searchBar.handleSearch(userInput, users);
                    
                    if (result != -1) {
                        Requests req = new Requests(F);
                        boolean interacting = true;
                        
                        while (interacting) {
                            System.out.println("\nWhat would you like to do?");
                            
                            if (F.friendsList.contains(users.get(result))) {
                                System.out.println("1. Remove");
                                System.out.println("2. See profile");
                                System.out.println("3. Message");
                                System.out.println("4. Back");
                                System.out.print("Choose an option: ");
                                
                                String userChoice = scanner.nextLine().trim();
                                
                                switch (userChoice) {
                                    case "1":
                                        try {
                                            req.Remove_Friend(users.get(result));
                                            interacting = false;
                                        } catch (foundException e) {
                                            System.out.println("Error: " + e.getMessage());
                                        }
                                        break;
                                    case "2":
                                        F.see_profile_users(users.get(result), F, users, posts);
                                        break;
                                    case "3":
                                        try {
                                            objects_messenger = load.loadAllObjectsMessenger();
                                            messenger.messenger_chat(current_user, users.get(result).id, objects_messenger);
                                            interacting = false;
                                        } catch (ClassNotFoundException | IOException e) {
                                            System.out.println("Error loading messenger: " + e.getMessage());
                                        }
                                        break;
                                    case "4":
                                        interacting = false;
                                        break;
                                    default:
                                        System.out.println("Invalid option. Please try again.");
                                }
                            } else {
                                System.out.println("1. Add friend");
                                System.out.println("2. See profile");
                                System.out.println("3. Back");
                                req.Friend_Suggestion(users.get(result));
                                System.out.print("Choose an option: ");
                                
                                String userChoice = scanner.nextLine().trim();
                                
                                switch (userChoice) {
                                    case "1":
                                        try {
                                            req.AddFriend(users.get(result));
                                            interacting = false;
                                        } catch (foundException e) {
                                            System.out.println("Error: " + e.getMessage());
                                        }
                                        break;
                                    case "2":
                                        int index = User.findUserIndexById(users, result);
                                        F.see_profile_users(users.get(index), F, users, posts);
                                        break;
                                    case "3":
                                        interacting = false;
                                        break;
                                    default:
                                        System.out.println("Invalid option. Please try again.");
                                }
                            }
                        }
                    } else {
                        System.out.println("No user found with that username.");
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
}
