package com.ebook.model;

public class User {
    private int userId;
    private String username;
    private String email;
    private String password;
    private String role;
    private String firstName;
    private String lastName;
    private boolean isActive;

    // Constructors
    public User() {}

    public User(int userId, String username, String email, String role, String firstName, String lastName) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.role = role;
        this.firstName = firstName;
        this.lastName = lastName;
        this.isActive = true;
    }

    // Getters and Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    // Additional methods for table display
    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getStatus() {
        return isActive ? "Active" : "Inactive";
    }

    public String getDummy() { return ""; } // For table actions column
}