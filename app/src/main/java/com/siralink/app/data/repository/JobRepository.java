package com.siralink.app.data.repository;

import android.content.Context;
import androidx.lifecycle.MutableLiveData;

import com.siralink.app.data.models.Job;
import com.siralink.app.data.models.JobApplication;
import com.siralink.app.data.remote.ApiInterface;
import com.siralink.app.data.remote.RetrofitClient;
import com.siralink.app.utils.NetworkResult;
import com.siralink.app.utils.SharedPrefManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.List;
import java.util.Map;

public class JobRepository {
    private static JobRepository instance;
    private final ApiInterface api;

    private JobRepository() {
        api = RetrofitClient.getInstance().create(ApiInterface.class);
    }

    public static synchronized JobRepository getInstance() {
        if (instance == null) {
            instance = new JobRepository();
        }
        return instance;
    }

    /**
     * Create a new Job (Employer Only)
     */
    public void createJob(Map<String, Object> jobData, MutableLiveData<NetworkResult<Job>> liveData, Context context) {
        liveData.postValue(NetworkResult.loading());

        String token = SharedPrefManager.getInstance(context).getAuthToken();
        if (token == null) {
            liveData.postValue(NetworkResult.error("Please login again", null));
            return;
        }

        api.postJob("Bearer " + token, jobData).enqueue(new Callback<Job>() {
            @Override
            public void onResponse(Call<Job> call, Response<Job> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(NetworkResult.success(response.body()));
                } else {
                    liveData.postValue(NetworkResult.error("Failed to post job: " + response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<Job> call, Throwable t) {
                liveData.postValue(NetworkResult.error("Network error: " + t.getMessage(), null));
            }
        });
    }

    // Get all public jobs (for seekers)
    public void getAllJobs(MutableLiveData<NetworkResult<List<Job>>> liveData) {
        liveData.postValue(NetworkResult.loading());

        api.getAllJobs().enqueue(new Callback<List<Job>>() {
            @Override
            public void onResponse(Call<List<Job>> call, Response<List<Job>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(NetworkResult.success(response.body()));
                } else {
                    liveData.postValue(NetworkResult.error("Failed to load jobs", null));
                }
            }

            @Override
            public void onFailure(Call<List<Job>> call, Throwable t) {
                liveData.postValue(NetworkResult.error("Network error: " + t.getMessage(), null));
            }
        });
    }

    // Get single job by ID
    public void getJobById(int jobId, MutableLiveData<NetworkResult<Job>> liveData) {
        liveData.postValue(NetworkResult.loading());

        api.getJob(jobId).enqueue(new Callback<Job>() {
            @Override
            public void onResponse(Call<Job> call, Response<Job> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(NetworkResult.success(response.body()));
                } else {
                    liveData.postValue(NetworkResult.error("Job not found", null));
                }
            }

            @Override
            public void onFailure(Call<Job> call, Throwable t) {
                liveData.postValue(NetworkResult.error("Network error: " + t.getMessage(), null));
            }
        });
    }

    // Get jobs posted by current employer
    public void getMyJobs(MutableLiveData<NetworkResult<List<Job>>> liveData, Context context) {
        liveData.postValue(NetworkResult.loading());
        String token = SharedPrefManager.getInstance(context).getAuthToken();
        if (token == null) {
            liveData.postValue(NetworkResult.error("Please login again", null));
            return;
        }

        api.getMyJobs("Bearer " + token).enqueue(new Callback<List<Job>>() {
            @Override
            public void onResponse(Call<List<Job>> call, Response<List<Job>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(NetworkResult.success(response.body()));
                } else {
                    liveData.postValue(NetworkResult.error("Failed to load your jobs", null));
                }
            }

            @Override
            public void onFailure(Call<List<Job>> call, Throwable t) {
                liveData.postValue(NetworkResult.error("Network error: " + t.getMessage(), null));
            }
        });
    }

    // Get single application detail (for employer)
    public void getApplicationDetail(int applicationId,
                                     MutableLiveData<NetworkResult<JobApplication>> liveData,
                                     Context context) {
        liveData.postValue(NetworkResult.loading());

        String token = SharedPrefManager.getInstance(context).getAuthToken();
        if (token == null) {
            liveData.postValue(NetworkResult.error("Please login again", null));
            return;
        }

        api.getApplicationDetail(applicationId, "Bearer " + token).enqueue(new Callback<JobApplication>() {
            @Override
            public void onResponse(Call<JobApplication> call, Response<JobApplication> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(NetworkResult.success(response.body()));
                } else {
                    liveData.postValue(NetworkResult.error("Failed to load applicant details", null));
                }
            }

            @Override
            public void onFailure(Call<JobApplication> call, Throwable t) {
                liveData.postValue(NetworkResult.error("Network error: " + t.getMessage(), null));
            }
        });
    }

    // Update application status (Reviewed / Accepted / Rejected)
    public void updateApplicationStatus(int applicationId,
                                        Map<String, String> statusBody,
                                        MutableLiveData<NetworkResult<Void>> liveData,
                                        Context context) {
        liveData.postValue(NetworkResult.loading());
        String token = SharedPrefManager.getInstance(context).getAuthToken();
        if (token == null) {
            liveData.postValue(NetworkResult.error("Please login again", null));
            return;
        }

        api.updateApplicationStatus(applicationId, statusBody, "Bearer " + token).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    liveData.postValue(NetworkResult.success(null));
                } else {
                    liveData.postValue(NetworkResult.error("Failed to update status", null));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                liveData.postValue(NetworkResult.error("Network error: " + t.getMessage(), null));
            }
        });
    }
}