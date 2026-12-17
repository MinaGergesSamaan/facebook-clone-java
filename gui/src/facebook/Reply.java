package facebook;

import java.io.Serializable;

public class Reply extends comments implements Serializable {
    private static final long serialVersionUID = 1L;
    private int parentCommentId; // ID of the comment this reply is responding to
    private int replyId; // Unique identifier for the reply
    private static int replyCounter = 0; // Static counter for generating unique reply IDs

    // Constructor
    public Reply(String userName, int userId, String text, int parentCommentId) {
        super(userName, userId, text); // Call the parent class constructor
        this.parentCommentId = parentCommentId;
        this.replyId = ++replyCounter;
    }

    // Getter for parent comment ID
    public int getParentCommentId() {
        return parentCommentId;
    }

    // Getter for reply ID
    public int getReplyId() {
        return replyId;
    }

    // Override the toString method to include reply-specific information
    @Override
    public String toString() {
        return "↳ Reply to comment: " + getParentCommentId() + "\n" +
               "   User: " + getUserName() + "\n" +
               "   Reply: " + getText() + "\n" +
               "   Reactions: " + String.join(", ", getReactions()) + "\n" +
               "   ---------------------------";
    }

    // Override editComment to add reply-specific message
    @Override
    public void editComment(String newText) {
        super.editComment(newText);
        System.out.println("Reply " + replyId + " has been edited.");
    }

    // Override deleteComment to add reply-specific message
    @Override
    public void deleteComment() {
        super.deleteComment();
        System.out.println("Reply " + replyId + " has been deleted.");
    }

    // Method to check if this reply belongs to a specific comment
    public boolean isReplyTo(int commentId) {
        return this.parentCommentId == commentId;
    }
} 