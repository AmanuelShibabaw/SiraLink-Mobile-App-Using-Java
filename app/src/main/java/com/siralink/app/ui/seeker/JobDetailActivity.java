package com.siralink.app.ui.seeker;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.siralink.app.R;
import com.siralink.app.data.models.Job;
import com.siralink.app.data.models.Skill;
import com.siralink.app.utils.LanguageManager;
import com.siralink.app.utils.TranslationHelper;

public class JobDetailActivity extends AppCompatActivity {

    private TextView tvJobTitle, tvCompanyName, tvLocation, tvSalary, tvJobType, tvDescription;
    private ChipGroup chipGroupSkills;
    private Button btnApply;
    private ProgressBar progressBar;
    private SeekerViewModel seekerViewModel;
    private int jobId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageManager.setLocale(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_detail);

        jobId = getIntent().getIntExtra("job_id", -1);
        if (jobId == -1) {
            Toast.makeText(this, "Invalid job ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupViewModel();
        loadJobDetails();
    }

    private void initViews() {
        tvJobTitle = findViewById(R.id.tvJobTitle);
        tvCompanyName = findViewById(R.id.tvCompanyName);
        tvLocation = findViewById(R.id.tvLocation);
        tvSalary = findViewById(R.id.tvSalary);
        tvJobType = findViewById(R.id.tvJobType);
        tvDescription = findViewById(R.id.tvDescription);
        chipGroupSkills = findViewById(R.id.chipGroupSkills);
        btnApply = findViewById(R.id.btnApply);
        progressBar = findViewById(R.id.progressBar);

        if (btnApply != null) {
            btnApply.setOnClickListener(v -> openApplyScreen());
            btnApply.setText(TranslationHelper.get(this, "apply_now"));
        }
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle(TranslationHelper.get(this, "job_details"));
            }
            toolbar.setNavigationOnClickListener(v -> finish());
        }
    }

    private void setupViewModel() {
        seekerViewModel = new ViewModelProvider(this).get(SeekerViewModel.class);

        seekerViewModel.getJobDetailLiveData().observe(this, result -> {
            if (progressBar != null) progressBar.setVisibility(View.GONE);

            if (result != null && result.isSuccess() && result.getData() != null) {
                populateJobDetails(result.getData());
            } else {
                // ✅ SAFE Toast handling
                String message = "Failed to load job details";
                if (result != null && result.getMessage() != null && !result.getMessage().isEmpty()) {
                    message = result.getMessage();
                }

                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadJobDetails() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        seekerViewModel.fetchJobById(jobId);
    }

    private void populateJobDetails(Job job) {
        if (tvJobTitle != null) tvJobTitle.setText(job.getTitle());

        if (tvCompanyName != null && job.getCompany() != null) {
            tvCompanyName.setText(job.getCompany().getName());
        }

        if (tvLocation != null) tvLocation.setText(job.getLocation());

        if (tvSalary != null) {
            if (job.getSalaryMin() != null && job.getSalaryMax() != null) {
                tvSalary.setText(String.format("$%s - $%s", job.getSalaryMin(), job.getSalaryMax()));
            } else {
                tvSalary.setText(TranslationHelper.get(this, "competitive_salary"));
            }
        }

        if (tvJobType != null && job.getJobType() != null) {
            String jobTypeKey = job.getJobType().replace("-", "_");
            tvJobType.setText(TranslationHelper.get(this, jobTypeKey));
        }

        if (tvDescription != null) tvDescription.setText(job.getDescription());

        if (chipGroupSkills != null) {
            chipGroupSkills.removeAllViews();
            if (job.getSkills() != null) {
                for (Skill skill : job.getSkills()) {
                    if (skill != null && skill.getName() != null) {
                        addSkillChip(skill.getName());
                    }
                }
            }
        }
    }

    private void addSkillChip(String name) {
        Chip chip = new Chip(this);
        chip.setText(name);

        int primaryColor = ContextCompat.getColor(this, R.color.primary_green);
        chip.setChipBackgroundColor(ColorStateList.valueOf(primaryColor));
        chip.setTextColor(ColorStateList.valueOf(
                ContextCompat.getColor(this, android.R.color.white)
        ));

        chip.setClickable(false);
        chip.setCloseIconVisible(false);
        chipGroupSkills.addView(chip);
    }

    private void openApplyScreen() {
        Intent intent = new Intent(this, ApplyJobActivity.class);
        intent.putExtra("job_id", jobId);

        if (tvJobTitle != null) {
            intent.putExtra("job_title", tvJobTitle.getText().toString());
        }
        if (tvCompanyName != null) {
            intent.putExtra("company_name", tvCompanyName.getText().toString());
        }

        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(
                    TranslationHelper.get(this, "job_details")
            );
        }
    }
}
