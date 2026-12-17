package com.team22.laundry.model;

public class User {
    private int userId;
    private String fullName;
    private String phone;
    private String username;
    private String password;
    private String role; // "Admin" or "User"

    public User(int userId, String fullName, String phone, String username, String password, String role) {
        this.userId = userId;
        this.fullName = fullName;
        this.phone = phone;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isAdmin() {
        return "Admin".equalsIgnoreCase(role);
    }

    @Override
    public String toString() {
        return "#" + userId + " | " + fullName + " | " + username + " | role=" + role;
    }
}
