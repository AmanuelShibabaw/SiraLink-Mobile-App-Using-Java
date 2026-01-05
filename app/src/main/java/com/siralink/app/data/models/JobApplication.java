package com.siralink.app.data.models;

import com.google.gson.annotations.SerializedName;

public class JobApplication {
    private int id;
    private int job_id;
    private int user_id;
    private String status; // pending, reviewed, accepted, rejected

    @SerializedName("cover_letter")
    private String cover_letter;

    @SerializedName("resume_snapshot_url")
    private String resume_snapshot_url;

    private String applied_at;
    private Job job; // Optional: populated when fetching user's applications

    // Seeker details (populated for Employer view)
    private String seekerName;
    private String seekerEmail;
    private String seekerPhone;

    // --- Getters ---

    public int getId() {
        return id;
    }

    public int getJobId() {
        return job_id;
    }

    public int getUserId() {
        return user_id;
    }

    public String getStatus() {
        return status;
    }

    public String getCoverLetter() {
        return cover_letter;
    }

    public String getResumeSnapshotUrl() {
        return resume_snapshot_url;
    }

    /**
     * Alias for getResumeSnapshotUrl() to match Activity requirements
     */
    public String getResumeUrl() {
        return resume_snapshot_url;
    }

    public String getAppliedAt() {
        return applied_at;
    }

    public Job getJob() {
        return job;
    }

    public String getSeekerName() {
        return seekerName;
    }

    public String getSeekerEmail() {
        return seekerEmail;
    }

    public String getSeekerPhone() {
        return seekerPhone;
    }

    // --- Setters ---

    public void setStatus(String status) {
        this.status = status;
    }

    public void setSeekerName(String seekerName) {
        this.seekerName = seekerName;
    }

    public void setSeekerEmail(String seekerEmail) {
        this.seekerEmail = seekerEmail;
    }

    public void setSeekerPhone(String seekerPhone) {
        this.seekerPhone = seekerPhone;
    }
}