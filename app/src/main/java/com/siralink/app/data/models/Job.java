package com.siralink.app.data.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Job {
    private int id;
    private String title;
    private String description;
    private String location;

    @SerializedName("job_type")
    private String jobType;

    @SerializedName("salary_min")
    private Double salaryMin;

    @SerializedName("salary_max")
    private Double salaryMax;

    @SerializedName("is_featured")
    private int isFeatured; // MySQL returns 1/0

    private Company company;
    private List<Skill> skills;

    // --- GETTERS ---

    public int getId() { return id; }

    public String getTitle() { return title; }

    // FIXED: Added missing description getter
    public String getDescription() { return description; }

    public String getLocation() { return location; }

    // FIXED: Added missing jobType getter
    public String getJobType() { return jobType; }

    public Double getSalaryMin() { return salaryMin; }

    public Double getSalaryMax() { return salaryMax; }

    public boolean isFeatured() { return isFeatured == 1; }

    public Company getCompany() { return company; }

    public List<Skill> getSkills() { return skills; }
}