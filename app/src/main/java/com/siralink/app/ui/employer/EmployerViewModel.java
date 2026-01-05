// ui/employer/EmployerViewModel.java
package com.siralink.app.ui.employer;

import android.app.Application;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.siralink.app.data.models.Job;
import com.siralink.app.data.models.JobApplication;
import com.siralink.app.data.repository.JobRepository;
import com.siralink.app.utils.NetworkResult;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class EmployerViewModel extends AndroidViewModel {

    private final JobRepository jobRepository;

    // LiveData for employer's posted jobs
    private final MutableLiveData<NetworkResult<List<Job>>> myJobsLiveData = new MutableLiveData<>();

    // LiveData for single applicant (job application) details
    private final MutableLiveData<NetworkResult<JobApplication>> applicantDetailLiveData = new MutableLiveData<>();

    public EmployerViewModel(@NonNull Application application) {
        super(application);
        jobRepository = JobRepository.getInstance();
    }

    // === My Jobs ===
    public LiveData<NetworkResult<List<Job>>> getMyJobsLiveData() {
        return myJobsLiveData;
    }

    public void fetchMyJobs() {
        Context context = getApplication().getApplicationContext();
        jobRepository.getMyJobs(myJobsLiveData, context);
    }

    // === Applicant Detail ===
    public LiveData<NetworkResult<JobApplication>> getApplicantDetailLiveData() {
        return applicantDetailLiveData;
    }

    public void fetchApplicantDetail(int applicationId) {
        Context context = getApplication().getApplicationContext();
        jobRepository.getApplicationDetail(applicationId, applicantDetailLiveData, context);
    }

    // === Update Application Status ===
    public void updateApplicationStatus(int applicationId,
                                        Map<String, String> statusBody,
                                        Consumer<NetworkResult<Void>> callback) {
        MutableLiveData<NetworkResult<Void>> statusLiveData = new MutableLiveData<>();
        Context context = getApplication().getApplicationContext();

        statusLiveData.observeForever(result -> callback.accept(result));

        jobRepository.updateApplicationStatus(applicationId, statusBody, statusLiveData, context);
    }
}