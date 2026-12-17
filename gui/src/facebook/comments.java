package facebook;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class comments implements Serializable{
	private static final long serialVersionUID = 1L;
    private String userName;
    private int userId; // Adding user ID
    private String text;
    private List<String> reactions;
    private ArrayList<comments> replies;

    public comments(String userName, int userId, String text) {
        this.userName = userName;
        this.userId = userId;
        this.text = text;
        this.reactions = new ArrayList<>();
        this.replies = new ArrayList<>();
    }

    public void addReaction(String reaction) {
        reactions.add(reaction);
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getUserName() {
        return userName;
    }

    public int getUserId() {
        return userId;
    }

    public List<String> getReactions() {
        return reactions;
    }

    // Function to edit the comment
    public void editComment(String newText) {
        setText(newText);
        System.out.println("The comment was edited to: " + getText());
    }

    // Function to delete the comment
    public void deleteComment() {
        setText("");
        reactions.clear();
        System.out.println("The comment was deleted.");
    }

    public ArrayList<comments> getReplies() {
        return replies;
    }

    @Override
    public String toString() {
        return "User: " + userName + "\nComment: " + text + "\nReactions: " + String.join(", ", reactions) + "\n---------------------------";
    }
}