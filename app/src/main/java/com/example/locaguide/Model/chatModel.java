package com.example.locaguide.Model;

// chatModel.java
public class chatModel {
    private String name;
    private String message;
    private String senderId;
    private String receiverId;
    private long timestamp;
    private String senderPicture;
    public chatModel() {
        // Required empty constructor for Firebase deserialization
    }
    public chatModel(String name,String message, String senderId, String receiverId, long timestamp, String senderPicture) {
      this.name = name;
        this.message = message;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.timestamp = timestamp;
        this.senderPicture = senderPicture;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

// Getters and Setters

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getSenderPicture() {
        return senderPicture;
    }

    public void setSenderPicture(String senderPicture) {
        this.senderPicture = senderPicture;
    }
}