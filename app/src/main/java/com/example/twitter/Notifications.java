package com.example.twitter;

import java.util.List;

/**
 * Model class representing a notification in the X app.
 * Supports different notification types: likes, retweets, mentions, follows, and replies.
 */
public class Notifications {
    public static final String TYPE_LIKE = "like";
    public static final String TYPE_RETWEET = "retweet";
    public static final String TYPE_MENTION ="mention";
    public static final String TYPE_FOLLOW = "follow";
    public static final String TYPE_REPLY = "reply";
    public static final String TYPE_QUOTE ="quote";


    /** Unique notification ID */
    private String id;

    /** Type of notification (like, retweet, follow, etc.) */
    private String type;

    /** User who triggered the notification */
    private User user;

    /** Additional users (for "X and Y others" notifications) */
    private List<User> additionalUsers;

    /** Count of additional users */
    private int additionalCount;

    /** Related tweet content (if applicable) */
    private String tweetContent;

    /** Related tweet image URL (if applicable) */
    private String tweetImageUrl;

    /** Timestamp in milliseconds */
    private long timestamp;

    /** Whether notification has been read */
    private boolean isRead;

    /** Related tweet ID */
    private String tweetId;

    public Notifications(String id, String type, User user,long timestamp){
        this.id = id;
        this.type = type;
        this.user = user;
        this.timestamp = timestamp;
    }

    // ==================== Getters & Setters ====================

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<User> getAdditionalUsers() {
        return additionalUsers;
    }

    public void setAdditionalUsers(List<User> additionalUsers) {
        this.additionalUsers = additionalUsers;
    }

    public int getAdditionalCount() {
        return additionalCount;
    }

    public void setAdditionalCount(int additionalCount) {
        this.additionalCount = additionalCount;
    }

    public String getTweetContent() {
        return tweetContent;
    }

    public void setTweetContent(String tweetContent) {
        this.tweetContent = tweetContent;
    }

    public String getTweetImageUrl() {
        return tweetImageUrl;
    }

    public void setTweetImageUrl(String tweetImageUrl) {
        this.tweetImageUrl = tweetImageUrl;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public String getTweetId() {
        return tweetId;
    }

    public void setTweetId(String tweetId) {
        this.tweetId = tweetId;
    }

    public String getAvatarUrl(){
        return user.getAvatarUrl();
    }
    public static class User {
        private String userId;
        private String username;
        private String displayName;
        private String avatarUrl;
        private boolean isVerified;

        public User(String userId, String username, String displayName, String avatarUrl) {
            this.userId = userId;
            this.username = username;
            this.displayName = displayName;
            this.avatarUrl = avatarUrl;
        }

        public String getUserId() {
            return userId;
        }

        public String getUsername() {
            return username;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getAvatarUrl() {
            return avatarUrl;
        }

        public boolean isVerified() {
            return isVerified;
        }

        public void setVerified(boolean verified) {
            isVerified = verified;
        }
    }

    // ==================== Helper Methods ====================

    /**
     * Gets the notification text based on type and user count
     * @return Formatted notification text
     */

    public String getNotificationText() {
        String userName = user.getDisplayName();
        String text = "";

        switch (type) {
            case TYPE_LIKE:
                if (additionalCount > 0) {
                    text = userName + " and " + additionalCount + " others liked your post";
                } else {
                    text = userName + " liked your post";
                }
                break;

            case TYPE_RETWEET:
                if (additionalCount > 0) {
                    text = userName + " and " + additionalCount + " others reposted your post";
                } else {
                    text = userName + " reposted your post";
                }
                break;

            case TYPE_MENTION:
                text = userName + " mentioned you in a post";
                break;

            case TYPE_FOLLOW:
                text = userName + " followed you";
                break;

            case TYPE_REPLY:
                text = userName + " replied to your post";
                break;

            case TYPE_QUOTE:
                text = userName + " quoted your post";
                break;

            default:
                text = userName + " interacted with your post";
        }

        return text;
    }

    /**
     * Gets the relative time string (e.g., "2h", "1d")
     * @return Formatted time string
     */
    public String getRelativeTime() {
        long diff = System.currentTimeMillis() - timestamp;
        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (seconds < 60) {
            return seconds + "s";
        } else if (minutes < 60) {
            return minutes + "m";
        } else if (hours < 24) {
            return hours + "h";
        } else if (days < 7) {
            return days + "d";
        } else {
            return (days / 7) + "w";
        }
    }



}


