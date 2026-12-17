package facebook;

import java.io.File;

public class dir_setup {

    static final String DIRECTORY = "Database/";
    
    static String Messenger = DIRECTORY + "Messenger/";
    static String Message = DIRECTORY + "Message/";
    static String Friends = DIRECTORY + "Friends/";
    static String Users = DIRECTORY + "Users/";
    static String Posts = DIRECTORY + "Posts/";
    
    public static void setupDirectory() {
    	Create_folder(DIRECTORY);
    	
    	Create_folder(Messenger);
    	Create_folder(Message);
    	Create_folder(Friends);
    	Create_folder(Users);
    	Create_folder(Posts);
    }
    
    private static void Create_folder(String DIRECTORY) {
    	File dir = new File(DIRECTORY);
        if (!dir.exists()) {
            dir.mkdirs();
            System.out.println("Created directory: " + DIRECTORY);
        }
    }
}
