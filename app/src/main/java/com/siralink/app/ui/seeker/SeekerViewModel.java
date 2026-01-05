// ui/seeker/SeekerViewModel.java
package com.siralink.app.ui.seeker;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.siralink.app.data.models.Job;
import com.siralink.app.data.repository.JobRepository;
import com.siralink.app.utils.NetworkResult;
import java.util.List;

public class SeekerViewModel extends AndroidViewModel {

    private final JobRepository jobRepository;
    private final MutableLiveData<NetworkResult<List<Job>>> jobsLiveData = new MutableLiveData<>();
    private final MutableLiveData<NetworkResult<Job>> jobDetailLiveData = new MutableLiveData<>();

    public SeekerViewModel(@NonNull Application application) {
        super(application);
        jobRepository = JobRepository.getInstance();
    }

    public LiveData<NetworkResult<List<Job>>> getJobsLiveData() {
        return jobsLiveData;
    }

    public LiveData<NetworkResult<Job>> getJobDetailLiveData() {
        return jobDetailLiveData;
    }

    public void fetchAllJobs() {
        jobRepository.getAllJobs(jobsLiveData);
    }

    public void fetchJobById(int jobId) {
        jobRepository.getJobById(jobId, jobDetailLiveData);
    }
}