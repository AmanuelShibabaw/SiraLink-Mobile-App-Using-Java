package com.siralink.app.ui.employer;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.siralink.app.data.models.Job;
import com.siralink.app.data.repository.JobRepository;
import com.siralink.app.utils.NetworkResult;

import java.util.HashMap;
import java.util.Map;

public class JobViewModel extends AndroidViewModel {

    private final JobRepository repository = JobRepository.getInstance();
    private final MutableLiveData<NetworkResult<Job>> postJobResult = new MutableLiveData<>();

    public JobViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<NetworkResult<Job>> getPostJobResult() {
        return postJobResult;
    }

    /**
     * Prepares data and calls repository.createJob
     */
    public void postJob(String title, String description, String location,
                        String jobType, String salaryMin, String salaryMax) {

        Map<String, Object> jobData = new HashMap<>();
        jobData.put("title", title);
        jobData.put("description", description);
        jobData.put("location", location);
        jobData.put("type", jobType);
        jobData.put("salaryMin", salaryMin);
        jobData.put("salaryMax", salaryMax);

        repository.createJob(jobData, postJobResult, getApplication().getApplicationContext());
    }
}
