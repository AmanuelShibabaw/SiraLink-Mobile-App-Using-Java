package com.siralink.app.data.models;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("id")
    private int id;

    @SerializedName("email")
    private String email;

    @SerializedName("role")
    private String role;

    @SerializedName("subscription_plan")
    private String subscription_plan;

    @SerializedName("subscription_ends_at")
    private String subscription_ends_at;

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getSubscriptionPlan() { return subscription_plan; }
    public void setSubscriptionPlan(String plan) { this.subscription_plan = plan; }

    public String getSubscriptionEndsAt() { return subscription_ends_at; }
    public void setSubscriptionEndsAt(String date) { this.subscription_ends_at = date; }
}