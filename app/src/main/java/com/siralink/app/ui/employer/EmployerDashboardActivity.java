package com.siralink.app.ui.employer;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.siralink.app.R;
import com.siralink.app.ui.adapters.JobAdapter;
import com.siralink.app.data.models.Job;
import com.siralink.app.ui.auth.LoginActivity;
import com.siralink.app.ui.seeker.JobDetailActivity;
import com.siralink.app.utils.LanguageManager;
import com.siralink.app.utils.SharedPrefManager;
import com.siralink.app.utils.TranslationHelper;
import java.util.List;

public class EmployerDashboardActivity extends AppCompatActivity implements JobAdapter.OnJobClickListener {

    private RecyclerView recyclerJobs;
    private TextView tvNoJobs;
    private Button btnPostJob;
    private ProgressBar progressBar;
    private FloatingActionButton fabPostJob;

    private EmployerViewModel employerViewModel;
    private JobAdapter jobAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageManager.setLocale(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employer_dashboard);

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupViewModel();
        loadMyJobs();
    }

    private void initViews() {
        recyclerJobs = findViewById(R.id.recyclerEmployerJobs);
        tvNoJobs = findViewById(R.id.tvNoJobs);
        btnPostJob = findViewById(R.id.btnPostJob);
        progressBar = findViewById(R.id.progressBar); // If this is null in XML, we handle it below
        fabPostJob = findViewById(R.id.fabPostJob);

        if (btnPostJob != null) {
            btnPostJob.setOnClickListener(v -> startActivity(new Intent(this, PostJobActivity.class)));
        }
        if (fabPostJob != null) {
            fabPostJob.setOnClickListener(v -> startActivity(new Intent(this, PostJobActivity.class)));
        }
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(TranslationHelper.get(this, "employer_dashboard"));
        }
    }

    private void setupRecyclerView() {
        jobAdapter = new JobAdapter(this);
        if (recyclerJobs != null) {
            recyclerJobs.setLayoutManager(new LinearLayoutManager(this));
            recyclerJobs.setAdapter(jobAdapter);
        }
    }

    private void setupViewModel() {
        employerViewModel = new ViewModelProvider(this).get(EmployerViewModel.class);
        employerViewModel.getMyJobsLiveData().observe(this, result -> {
            if (result == null) return;

            // Null-safe visibility check
            if (progressBar != null) progressBar.setVisibility(View.GONE);

            if (result.isSuccess() && result.getData() != null) {
                List<Job> jobs = result.getData();
                if (jobs.isEmpty()) {
                    if (tvNoJobs != null) {
                        tvNoJobs.setVisibility(View.VISIBLE);
                        tvNoJobs.setText(TranslationHelper.get(this, "no_active_jobs"));
                    }
                    if (recyclerJobs != null) recyclerJobs.setVisibility(View.GONE);
                } else {
                    if (tvNoJobs != null) tvNoJobs.setVisibility(View.GONE);
                    if (recyclerJobs != null) {
                        recyclerJobs.setVisibility(View.VISIBLE);
                        jobAdapter.setJobList(jobs);
                    }
                }
            } else {
                Toast.makeText(this,
                        result.getMessage() != null ? result.getMessage() : "Unknown error",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadMyJobs() {
        // Null-safe visibility check
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        employerViewModel.fetchMyJobs();
    }

    @Override
    public void onJobClick(Job job) {
        Intent intent = new Intent(this, JobDetailActivity.class);
        intent.putExtra("job_id", job.getId());
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_seeker_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_toggle_language) {
            String currentLang = SharedPrefManager.getInstance(this).getLanguage();
            String newLang = (currentLang == null || currentLang.equals("en")) ? "am" : "en";
            SharedPrefManager.getInstance(this).saveLanguage(newLang);
            LanguageManager.setLocale(this);
            recreate();
            return true;
        }
        if (item.getItemId() == R.id.action_logout) {
            SharedPrefManager.getInstance(this).logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMyJobs();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(TranslationHelper.get(this, "employer_dashboard"));
        }
        if (btnPostJob != null) {
            btnPostJob.setText(TranslationHelper.get(this, "post_job"));
        }
    }
}