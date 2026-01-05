package com.siralink.app.data.models;

public class SeekerProfile {
    private int user_id;
    private String full_name;
    private String resume_url;
    private String bio;
    private String phone;

    // Getters and Setters
    public int getUserId() { return user_id; }
    public String getFullName() { return full_name; }
    public void setFullName(String fullName) { this.full_name = fullName; }

    public String getResumeUrl() { return resume_url; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}