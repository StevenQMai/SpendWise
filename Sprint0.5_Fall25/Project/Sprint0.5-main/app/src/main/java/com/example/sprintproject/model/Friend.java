package com.example.sprintproject.model;

/**
 * Model class representing a friend or friend request
 */
public class Friend {
    private String uid;
    private String username;
    private String email;
    private String profilePictureUrl;
    private String status; // "pending", "accepted", "blocked"

    // Default constructor required for Firebase
    public Friend() {
    }

    public Friend(String uid, String username, String email) {
        this.uid = uid;
        this.username = username;
        this.email = email;
        this.status = "accepted";
    }

    public Friend(String uid, String username, String email, String status) {
        this.uid = uid;
        this.username = username;
        this.email = email;
        this.status = status;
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

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Friend{"
                + "uid='" + uid + '\''
                + ", username='" + username + '\''
                + ", email='" + email + '\''
                + ", status='" + status + '\''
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

        Friend friend = (Friend) o;
        return uid != null ? uid.equals(friend.uid) : friend.uid == null;
    }

    @Override
    public int hashCode() {
        return uid != null ? uid.hashCode() : 0;
    }
}
