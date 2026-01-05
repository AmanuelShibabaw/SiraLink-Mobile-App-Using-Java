package com.siralink.app.ui.employer;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.siralink.app.R;
import com.siralink.app.utils.LanguageManager;
import com.siralink.app.utils.TranslationHelper;

public class PostJobActivity extends AppCompatActivity {

    private TextInputEditText etJobTitle, etDescription, etLocation, etSalaryMin, etSalaryMax;
    private TextInputLayout tilJobTitle, tilDescription, tilJobType, tilLocation, tilSalaryMin, tilSalaryMax;
    private AutoCompleteTextView autoCompleteJobType;
    private MaterialButton btnPostJob;
    private TextView tvHeaderTitle;
    private ProgressBar progressBar;

    private JobViewModel jobViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageManager.setLocale(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_job);

        initViews();
        setupToolbar();
        setupJobTypeSpinner();
        applyTranslations();

        // Initialize ViewModel
        jobViewModel = new ViewModelProvider(this).get(JobViewModel.class);

        // Observe post job result
        jobViewModel.getPostJobResult().observe(this, result -> {
            progressBar.setVisibility(View.GONE);
            btnPostJob.setEnabled(true);

            if (result == null) return;

            if (result.isSuccess()) {
                Toast.makeText(this, TranslationHelper.get(this, "job_posted_success"), Toast.LENGTH_SHORT).show();
                finish(); // Close activity after successful post
            } else {
                String msg = result.getMessage();
                if (msg == null || msg.trim().isEmpty()) msg = "Failed to post job";
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void initViews() {
        etJobTitle = findViewById(R.id.etJobTitle);
        etDescription = findViewById(R.id.etDescription);
        etLocation = findViewById(R.id.etLocation);
        etSalaryMin = findViewById(R.id.etSalaryMin);
        etSalaryMax = findViewById(R.id.etSalaryMax);

        tilJobTitle = findViewById(R.id.tilJobTitle);
        tilDescription = findViewById(R.id.tilDescription);
        tilJobType = findViewById(R.id.tilJobType);
        tilLocation = findViewById(R.id.tilLocation);
        tilSalaryMin = findViewById(R.id.tilSalaryMin);
        tilSalaryMax = findViewById(R.id.tilSalaryMax);

        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        autoCompleteJobType = findViewById(R.id.autoCompleteJobType);
        btnPostJob = findViewById(R.id.btnPostJob);
        progressBar = findViewById(R.id.progressBar);

        btnPostJob.setOnClickListener(v -> postJob());
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle(TranslationHelper.get(this, "post_new_job"));
            }
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }
    }

    private void setupJobTypeSpinner() {
        String[] jobTypes = {
                TranslationHelper.get(this, "full_time"),
                TranslationHelper.get(this, "part_time"),
                TranslationHelper.get(this, "contract"),
                TranslationHelper.get(this, "remote")
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, jobTypes);
        autoCompleteJobType.setAdapter(adapter);
    }

    private void postJob() {
        String title = etJobTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String jobType = autoCompleteJobType.getText().toString().trim();
        String salaryMin = etSalaryMin.getText().toString().trim();
        String salaryMax = etSalaryMax.getText().toString().trim();

        // Simple validation
        if (title.isEmpty() || description.isEmpty() || location.isEmpty() || jobType.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnPostJob.setEnabled(false);
        Toast.makeText(this, TranslationHelper.get(this, "processing"), Toast.LENGTH_SHORT).show();

        // Call ViewModel
        jobViewModel.postJob(title, description, location, jobType, salaryMin, salaryMax);
    }

    private void applyTranslations() {
        if (tvHeaderTitle != null) tvHeaderTitle.setText(TranslationHelper.get(this, "post_new_job"));
        if (btnPostJob != null) btnPostJob.setText(TranslationHelper.get(this, "post_job"));

        if (tilJobTitle != null) tilJobTitle.setHint(TranslationHelper.get(this, "job_title"));
        if (tilDescription != null) tilDescription.setHint(TranslationHelper.get(this, "job_description"));
        if (tilJobType != null) tilJobType.setHint(TranslationHelper.get(this, "job_type"));
        if (tilLocation != null) tilLocation.setHint(TranslationHelper.get(this, "location"));
        if (tilSalaryMin != null) tilSalaryMin.setHint(TranslationHelper.get(this, "min_salary"));
        if (tilSalaryMax != null) tilSalaryMax.setHint(TranslationHelper.get(this, "max_salary"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyTranslations();
        setupJobTypeSpinner();
    }
}
