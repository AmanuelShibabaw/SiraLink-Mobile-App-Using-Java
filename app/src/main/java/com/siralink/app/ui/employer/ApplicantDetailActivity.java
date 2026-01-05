package com.siralink.app.ui.employer;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import com.siralink.app.R;
import com.siralink.app.data.models.JobApplication;
import com.siralink.app.utils.LanguageManager;
import com.siralink.app.utils.TranslationHelper;
import java.util.HashMap;
import java.util.Map;

public class ApplicantDetailActivity extends AppCompatActivity {

    private TextView tvApplicantName, tvApplicantEmail, tvApplicantPhone, tvCoverLetter;
    private Button btnViewResume, btnAccept, btnReject, btnReviewed;
    private ProgressBar progressBar;
    private EmployerViewModel employerViewModel;

    private int applicationId;
    private JobApplication currentApplication;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageManager.setLocale(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_applicant_detail);

        applicationId = getIntent().getIntExtra("application_id", -1);
        if (applicationId == -1) {
            Toast.makeText(this, "Invalid ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupViewModel();
        loadApplicantData();
    }

    private void initViews() {
        tvApplicantName = findViewById(R.id.tvApplicantName);
        tvApplicantEmail = findViewById(R.id.tvApplicantEmail);
        tvApplicantPhone = findViewById(R.id.tvApplicantPhone);
        tvCoverLetter = findViewById(R.id.tvCoverLetter);
        btnViewResume = findViewById(R.id.btnViewResume);
        btnAccept = findViewById(R.id.btnAccept);
        btnReject = findViewById(R.id.btnReject);
        btnReviewed = findViewById(R.id.btnReviewed);
        progressBar = findViewById(R.id.progressBar);

        btnViewResume.setOnClickListener(v -> {
            if (currentApplication != null && currentApplication.getResumeUrl() != null) {
                // Handle PDF/Resume opening logic
                Toast.makeText(this, TranslationHelper.get(this, "opening_resume"), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, TranslationHelper.get(this, "no_resume"), Toast.LENGTH_SHORT).show();
            }
        });

        btnAccept.setOnClickListener(v -> updateStatus("accepted"));
        btnReject.setOnClickListener(v -> updateStatus("rejected"));
        btnReviewed.setOnClickListener(v -> updateStatus("reviewed"));
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle(TranslationHelper.get(this, "applicant_details"));
            }
            toolbar.setNavigationOnClickListener(v -> finish());
        }
    }

    private void setupViewModel() {
        employerViewModel = new ViewModelProvider(this).get(EmployerViewModel.class);
        employerViewModel.getApplicantDetailLiveData().observe(this, result -> {
            if (progressBar != null) progressBar.setVisibility(View.GONE);
            if (result.isSuccess() && result.getData() != null) {
                currentApplication = result.getData();
                populateData(currentApplication);
            } else {
                Toast.makeText(this, result.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadApplicantData() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        employerViewModel.fetchApplicantDetail(applicationId);
    }

    private void populateData(JobApplication app) {
        if (tvApplicantName != null) tvApplicantName.setText(app.getSeekerName());
        if (tvApplicantEmail != null) tvApplicantEmail.setText(app.getSeekerEmail());
        if (tvApplicantPhone != null) tvApplicantPhone.setText(app.getSeekerPhone());
        if (tvCoverLetter != null) {
            tvCoverLetter.setText(app.getCoverLetter() == null || app.getCoverLetter().isEmpty()
                    ? TranslationHelper.get(this, "no_cover_letter") : app.getCoverLetter());
        }
        updateButtonStates(app.getStatus());
    }

    private void updateStatus(String newStatus) {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        Map<String, String> body = new HashMap<>();
        body.put("status", newStatus);

        employerViewModel.updateApplicationStatus(applicationId, body, result -> {
            if (progressBar != null) progressBar.setVisibility(View.GONE);
            if (result.isSuccess()) {
                Toast.makeText(this, TranslationHelper.get(this, "status_updated"), Toast.LENGTH_SHORT).show();
                updateButtonStates(newStatus);
            } else {
                Toast.makeText(this, result.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateButtonStates(String status) {
        // Translate buttons dynamically
        btnAccept.setText(TranslationHelper.get(this, "accept"));
        btnReject.setText(TranslationHelper.get(this, "reject"));
        btnReviewed.setText(TranslationHelper.get(this, "mark_reviewed"));

        if ("accepted".equalsIgnoreCase(status)) {
            btnAccept.setEnabled(false);
            btnAccept.setAlpha(0.5f);
        } else if ("rejected".equalsIgnoreCase(status)) {
            btnReject.setEnabled(false);
            btnReject.setAlpha(0.5f);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(TranslationHelper.get(this, "applicant_details"));
        }
    }
}