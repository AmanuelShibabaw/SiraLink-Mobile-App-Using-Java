// data/models/ApplyRequest.java
package com.siralink.app.data.models;

public class ApplyRequest {
    private int job_id;
    private String cover_letter;

    public ApplyRequest(int jobId, String cover_letter) {
        this.job_id = jobId;
        this.cover_letter = cover_letter;
    }
}