package com.example.sprintproject.model;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String uid;
    private String username;
    private String email;
    private String displayName;
    private long createdAt;
    private String themePreference;
    
    // Profile fields
    private String profilePictureUrl;
    private int totalExpensesLogged;
    private int totalBudgetsCreated;
    private List<String> friendsList;
    private List<String> friendRequests;
    private List<String> friendRequestsSent;

    // Default constructor required for Firebase
    public User() {
        this.friendsList = new ArrayList<>();
        this.friendRequests = new ArrayList<>();
        this.friendRequestsSent = new ArrayList<>();
    }

    // Constructor with email
    public User(String email) {
        this.email = email;
        this.createdAt = System.currentTimeMillis();
    }

    // Full constructor
    public User(String uid, String email, String displayName) {
        this.uid = uid;
        this.email = email;
        this.displayName = displayName;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getThemePreference() {
        return themePreference;
    }

    public void setThemePreference(String themePreference) {
        this.themePreference = themePreference;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public int getTotalExpensesLogged() {
        return totalExpensesLogged;
    }

    public void setTotalExpensesLogged(int totalExpensesLogged) {
        this.totalExpensesLogged = totalExpensesLogged;
    }

    public int getTotalBudgetsCreated() {
        return totalBudgetsCreated;
    }

    public void setTotalBudgetsCreated(int totalBudgetsCreated) {
        this.totalBudgetsCreated = totalBudgetsCreated;
    }

    public List<String> getFriendsList() {
        if (friendsList == null) {
            friendsList = new ArrayList<>();
        }
        return friendsList;
    }

    public void setFriendsList(List<String> friendsList) {
        this.friendsList = friendsList;
    }

    public List<String> getFriendRequests() {
        if (friendRequests == null) {
            friendRequests = new ArrayList<>();
        }
        return friendRequests;
    }

    public void setFriendRequests(List<String> friendRequests) {
        this.friendRequests = friendRequests;
    }

    public List<String> getFriendRequestsSent() {
        if (friendRequestsSent == null) {
            friendRequestsSent = new ArrayList<>();
        }
        return friendRequestsSent;
    }

    public void setFriendRequestsSent(List<String> friendRequestsSent) {
        this.friendRequestsSent = friendRequestsSent;
    }

    @Override
    public String toString() {
        return "User{"
                + "uid='" + uid + '\''
                + ", username='" + username + '\''
                + ", email='" + email + '\''
                + ", displayName='" + displayName + '\''
                + ", createdAt=" + createdAt
                + ", themePreference='" + themePreference + '\''
                + ", profilePictureUrl='" + profilePictureUrl + '\''
                + ", totalExpensesLogged=" + totalExpensesLogged
                + ", totalBudgetsCreated=" + totalBudgetsCreated
                + ", friendsCount=" + (friendsList != null ? friendsList.size() : 0)
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        User user = (User) o;

        if (uid != null ? !uid.equals(user.uid) : user.uid != null) {
            return false;
        }
        return email != null ? email.equals(user.email) : user.email == null;
    }

    @Override
    public int hashCode() {
        int result = uid != null ? uid.hashCode() : 0;
        result = 31 * result + (email != null ? email.hashCode() : 0);
        return result;
    }
}

