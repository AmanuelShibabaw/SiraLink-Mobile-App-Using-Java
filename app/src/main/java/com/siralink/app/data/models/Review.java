package com.siralink.app.data.models;

public class Review {
    private int id;
    private int user_id;
    private int company_id;
    private int rating; // 1 to 5
    private String review_text;
    private String created_at;

    // Getters
    public int getRating() { return rating; }
    public String getReviewText() { return review_text; }
    public String getCreatedAt() { return created_at; }
}