package com.example.twitter;

public class GrokMessage {
    private String text;
    private Boolean isUser;
    private String timestamp;

    /**
     * Constructor to create a new GrokMessage instance
     *
     * @param text The message content
     * @param isUser True if message is from user, false if from Grok
     * @param timestamp Formatted time string
     */
    public GrokMessage(String text, Boolean isUser, String timestamp){
        this.text = text;
        this.isUser = isUser;
        this.timestamp = timestamp;
    }

    /**
     * Gets the message text content
     * @return The message text
     */
    public String getText(){
        return text;
    }

    public void setText(String text){
        this.text = text;
    }

    public boolean isUser(){
        return isUser;
    }
    public void setUser(boolean user){
        isUser = user;
    }
    public String getTimestamp(){
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
