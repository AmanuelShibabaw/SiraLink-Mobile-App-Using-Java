// ui/seeker/SeekerHomeFragment.java
package com.siralink.app.ui.seeker;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.siralink.app.R;
import com.siralink.app.ui.adapters.JobAdapter;
import com.siralink.app.data.models.Job;
import com.siralink.app.utils.TranslationHelper;

import java.util.List;

public class SeekerHomeFragment extends Fragment implements JobAdapter.OnJobClickListener {

    private RecyclerView recyclerJobs;
    private ProgressBar progressBar;
    private LinearLayout tvEmpty; // FIX: was TextView
    private JobAdapter jobAdapter;
    private SeekerViewModel seekerViewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_seeker_home, container, false);

        recyclerJobs = view.findViewById(R.id.recyclerJobs);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmpty = view.findViewById(R.id.tvEmpty); // FIX: now LinearLayout

        setupRecyclerView();
        setupViewModel();

        return view;
    }

    private void setupRecyclerView() {
        jobAdapter = new JobAdapter(this);
        recyclerJobs.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerJobs.setAdapter(jobAdapter);
    }

    private void setupViewModel() {
        seekerViewModel = new ViewModelProvider(this).get(SeekerViewModel.class);
        seekerViewModel.getJobsLiveData().observe(getViewLifecycleOwner(), result -> {
            progressBar.setVisibility(View.GONE);

            if (result.isSuccess()) {
                List<Job> jobs = result.getData();
                if (jobs == null || jobs.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    recyclerJobs.setVisibility(View.GONE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    recyclerJobs.setVisibility(View.VISIBLE);
                    jobAdapter.setJobList(jobs);
                }
            } else {
                // Show empty layout on error
                tvEmpty.setVisibility(View.VISIBLE);
            }
        });

        progressBar.setVisibility(View.VISIBLE);
        seekerViewModel.fetchAllJobs();
    }

    @Override
    public void onJobClick(Job job) {
        Intent intent = new Intent(requireContext(), JobDetailActivity.class);
        intent.putExtra("job_id", job.getId());
        startActivity(intent);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // FIX: Get inner TextView, not the LinearLayout
        TextView tvEmptyTitle = view.findViewById(R.id.tvEmptyTitle);
        tvEmptyTitle.setText(
                TranslationHelper.get(requireContext(), "no_jobs")
        );
    }
}
