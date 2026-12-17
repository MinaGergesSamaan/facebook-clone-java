package facebook;

import java.io.File;  // Import the File class
import java.io.IOException;  // Import the IOException class to handle errors




public class database {
  public static void main(String[] args) {
	    try {
	    	String folderPath = "Database";
        File folder = new File(folderPath);
        
        
        if (!folder.exists()) {
            if (folder.mkdir()) {
                System.out.println("Folder created successfully at: " + folderPath);
            } else {
                System.out.println("Failed to create the folder at: " + folderPath);
            }
        } else {
            System.out.println("Folder already exists at: " + folderPath);
        }
        
        
        
      File myObj = new File(".\\" + folderPath + "\\user.txt");
      
      
      
      
      
      if (myObj.createNewFile()) {
        System.out.println("File created: " + myObj.getName());
      }
      
      else {
        System.out.println("File already exists.");
      }
    } 
    
    catch (IOException e) {
      System.out.println("An error occurred.");
      e.printStackTrace();
    }
  }

	
}
