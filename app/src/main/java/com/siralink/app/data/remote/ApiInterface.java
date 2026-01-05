package com.siralink.app.data.remote;

import com.siralink.app.data.models.ApplyRequest;
import com.siralink.app.data.models.AuthResponse;
import com.siralink.app.data.models.Company;
import com.siralink.app.data.models.Job;
import com.siralink.app.data.models.JobApplication;
import com.siralink.app.data.models.Review;
import com.siralink.app.data.models.SeekerProfile;
import com.siralink.app.data.models.Skill;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PATCH;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface ApiInterface {

    // --- AUTHENTICATION ---
    @POST("auth/login")
    Call<AuthResponse> login(@Body Map<String, String> credentials);

    @POST("auth/register")
    Call<AuthResponse> register(@Body Map<String, String> details);

    // --- JOBS ---
    @GET("jobs")
    Call<List<Job>> getAllJobs();

    @GET("jobs/{id}")
    Call<Job> getJob(@Path("id") int jobId);

    @GET("jobs/company/{companyId}")
    Call<List<Job>> getJobsByCompany(@Path("companyId") int companyId);

    @GET("jobs/my")
    Call<List<Job>> getMyJobs(@Header("Authorization") String token);

    /**
     * POST a new job (Employer only)
     * Matches Node.js backend expectation for raw JSON body
     */
    @POST("jobs")
    Call<Job> postJob(
            @Header("Authorization") String token,
            @Body Map<String, Object> jobData
    );

    // --- SKILLS ---
    @GET("skills")
    Call<List<Skill>> getAllSkills();

    // --- PROFILE ---
    @GET("seeker/profile")
    Call<SeekerProfile> getSeekerProfile(@Header("Authorization") String token);

    @Multipart
    @POST("seeker/profile")
    Call<SeekerProfile> updateSeekerProfile(
            @Header("Authorization") String token,
            @Part("full_name") String fullName,
            @Part("bio") String bio,
            @Part("phone") String phone
    );

    // --- APPLICATIONS ---
    @POST("applications")
    Call<Void> applyJob(
            @Header("Authorization") String token,
            @Body ApplyRequest applyRequest
    );

    @GET("applications/user")
    Call<List<JobApplication>> getMyApplications(@Header("Authorization") String token);

    @GET("applications/{id}")
    Call<JobApplication> getApplicationDetail(@Path("id") int id, @Header("Authorization") String token);

    @PATCH("applications/{id}/status")
    Call<Void> updateApplicationStatus(
            @Path("id") int id,
            @Body Map<String, String> statusBody,
            @Header("Authorization") String token
    );

    // --- SAVED JOBS ---
    @POST("saved-jobs/{jobId}")
    Call<Void> saveJob(@Header("Authorization") String token, @Path("jobId") int jobId);

    @DELETE("saved-jobs/{jobId}")
    Call<Void> unsaveJob(@Header("Authorization") String token, @Path("jobId") int jobId);

    // --- COMPANY ---
    @GET("companies/{id}")
    Call<Company> getCompany(@Path("id") int companyId);

    // --- REVIEWS ---
    @GET("companies/{id}/reviews")
    Call<List<Review>> getCompanyReviews(@Path("id") int companyId);
    @POST("api/applications")
    Call<Void> applyForJob(
            @Header("Authorization") String token,
            @Body ApplyRequest request
    );

}