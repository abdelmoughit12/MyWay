package com.example.locaguide;

import androidx.annotation.Nullable;

import com.google.firebase.firestore.auth.User;

public class UserModel  {
    private String username;
    private String profilePictureUrl;
    private String email;
    private String uid;

    public UserModel(String username, String profilePictureUrl, String email, String uid) {
        this.username = username;
        this.profilePictureUrl = profilePictureUrl;
        this.email = email;
        this.uid = uid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }
}
