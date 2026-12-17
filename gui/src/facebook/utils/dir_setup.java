package facebook.utils;

import java.io.File;

public class dir_setup {
    public static void setupDirectory() {
        // Create database directory if it doesn't exist
        File databaseDir = new File("database");
        if (!databaseDir.exists()) {
            databaseDir.mkdir();
        }
        
        // Create subdirectories
        new File("database/users").mkdir();
        new File("database/posts").mkdir();
        new File("database/messenger").mkdir();
    }
} 