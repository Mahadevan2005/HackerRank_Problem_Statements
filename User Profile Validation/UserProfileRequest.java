package com.example.userprofile.dto;

import java.time.LocalDate;

public class UserProfileRequest {
    private String email;
    private String username;
    private String phoneNumber;
    private String bio;
    private String website;
    private LocalDate dateOfBirth;

    // Constructors
    public UserProfileRequest() {}

    public UserProfileRequest(String email, String username, String phoneNumber,
                            String bio, String website, LocalDate dateOfBirth) {
        this.email = email;
        this.username = username;
        this.phoneNumber = phoneNumber;
        this.bio = bio;
        this.website = website;
        this.dateOfBirth = dateOfBirth;
    }

    // Getters and Setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
}