package com.siralink.app.data.models;

public class Company {
    private int id;
    private int owner_id;
    private String name;
    private String logo_url;
    private String website_url;
    private String description;
    private String location;
    private boolean is_verified;
    private double avg_rating;
    private int review_count;

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getLogoUrl() { return logo_url; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public boolean isVerified() { return is_verified; }
    public double getAvgRating() { return avg_rating; }
    public int getReviewCount() { return review_count; }
}