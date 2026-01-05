package com.siralink.app.ui.seeker;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.MutableLiveData;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.siralink.app.R;
import com.siralink.app.data.models.ApplyRequest;
import com.siralink.app.data.repository.ApplicationRepository;
import com.siralink.app.utils.LanguageManager;
import com.siralink.app.utils.NetworkResult;
import com.siralink.app.utils.SharedPrefManager;
import com.siralink.app.utils.TranslationHelper;

public class ApplyJobActivity extends AppCompatActivity {

    private TextView tvTitle, tvSubtitle;
    private TextInputLayout tilCoverLetter;
    private TextInputEditText etCoverLetter;
    private Button btnSubmitApplication;
    private ProgressBar progressBar;

    private int jobId;
    private String jobTitle;
    private String companyName;

    private ApplicationRepository applicationRepository;
    private final MutableLiveData<NetworkResult<Void>> applyLiveData = new MutableLiveData<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageManager.setLocale(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_apply_job);

        jobId = getIntent().getIntExtra("job_id", -1);
        jobTitle = getIntent().getStringExtra("job_title");
        companyName = getIntent().getStringExtra("company_name");

        if (jobTitle == null) jobTitle = "";
        if (companyName == null) companyName = "";

        if (jobId == -1) {
            Toast.makeText(this, "Invalid Job ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupRepository();
        applyTranslations();
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tvTitle);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        tilCoverLetter = findViewById(R.id.tilCoverLetter);
        etCoverLetter = findViewById(R.id.etCoverLetter);
        btnSubmitApplication = findViewById(R.id.btnSubmitApplication);
        progressBar = findViewById(R.id.progressBar);

        btnSubmitApplication.setOnClickListener(v -> submitApplication());
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(TranslationHelper.get(this, "apply_now"));
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRepository() {
        applicationRepository = ApplicationRepository.getInstance();

        applyLiveData.observe(this, result -> {
            if (isFinishing()) return;

            progressBar.setVisibility(View.GONE);
            btnSubmitApplication.setEnabled(true);

            if (result == null) return;

            if (result.isSuccess()) {
                Toast.makeText(this,
                        TranslationHelper.get(this, "application_sent"),
                        Toast.LENGTH_LONG).show();
                setResult(RESULT_OK);
                finish();
            } else if (result.isError()) {
                Toast.makeText(this,
                        result.getMessage() != null ? result.getMessage() : "Application failed",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void submitApplication() {
        String coverLetter = etCoverLetter.getText() != null
                ? etCoverLetter.getText().toString().trim()
                : "";

        progressBar.setVisibility(View.VISIBLE);
        btnSubmitApplication.setEnabled(false);

        String token = SharedPrefManager.getInstance(this).getAuthToken();
        if (TextUtils.isEmpty(token)) {
            Toast.makeText(this,
                    TranslationHelper.get(this, "please_login_again"),
                    Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            btnSubmitApplication.setEnabled(true);
            return;
        }

        ApplyRequest request = new ApplyRequest(jobId, coverLetter);

        // ✅ PASS RAW TOKEN ONLY (Repository adds "Bearer ")
        applicationRepository.applyForJob(token, request, applyLiveData);
    }

    private void applyTranslations() {
        String header = TranslationHelper.get(this, "apply_now") + "\n" + jobTitle;
        if (!TextUtils.isEmpty(companyName)) {
            header += " @ " + companyName;
        }

        tvTitle.setText(header);
        tvSubtitle.setText(TranslationHelper.get(this, "apply_subtitle"));
        tilCoverLetter.setHint(TranslationHelper.get(this, "cover_letter_hint"));
        btnSubmitApplication.setText(TranslationHelper.get(this, "apply_now"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyTranslations();
    }
}
