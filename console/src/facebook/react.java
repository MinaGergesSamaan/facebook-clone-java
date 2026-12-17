package facebook;

import java.io.Serializable;
import java.util.ArrayList;

public class react implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum ReactionType {
        LIKE("👍"),
        LAUGH("😂"),
        LOVE("❤️"),
        ANGRY("😡"),
        WOW("😮"),
        CARE("🤗"),
        SAD("😢");

        private final String emoji;

        ReactionType(String emoji) {
            this.emoji = emoji;
        }

        public String getEmoji() {
            return emoji;
        }
    }

    private ArrayList<Integer> userIds;        // stores user IDs who reacted
    private ArrayList<ReactionType> reactions; // stores corresponding reactions
    private String itemId;                     // ID of post/comment/reply

    public react() {
        this.userIds = new ArrayList<>();
        this.reactions = new ArrayList<>();
    }

    public void addReaction(int userId, ReactionType type) {
        int index = userIds.indexOf(userId);
        if (index != -1) {
            // User already reacted, update their reaction
            reactions.set(index, type);
        } else {
            // New reaction
            userIds.add(userId);
            reactions.add(type);
        }
    }

    public void removeReaction(int userId) {
        int index = userIds.indexOf(userId);
        if (index != -1) {
            userIds.remove(index);
            reactions.remove(index);
        }
    }

    public ReactionType getUserReaction(int userId) {
        int index = userIds.indexOf(userId);
        return index != -1 ? reactions.get(index) : null;
    }

    public int getReactionCount() {
        return reactions.size();
    }

    public ArrayList<Integer> getUserIds() {
        return userIds;
    }

    public ArrayList<ReactionType> getReactions() {
        return reactions;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < reactions.size(); i++) {
            sb.append(reactions.get(i).getEmoji()).append(" ");
        }
        return sb.toString();
    }
}