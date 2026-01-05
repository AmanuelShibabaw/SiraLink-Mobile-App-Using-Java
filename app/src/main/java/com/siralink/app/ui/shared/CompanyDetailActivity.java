package com.siralink.app.ui.shared;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.siralink.app.R;
import com.siralink.app.utils.LanguageManager;
import com.siralink.app.utils.TranslationHelper;

public class CompanyDetailActivity extends AppCompatActivity {

    private ImageView ivCompanyLogo;
    private TextView tvCompanyName, tvLocation, tvDescription, tvAboutLabel, tvReviewsLabel, tvNoReviews;
    private RecyclerView recyclerReviews;
    private ProgressBar progressBar;
    private int companyId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageManager.setLocale(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_detail);

        // 1. Critical Intent Check: Prevent crash if opened incorrectly
        if (getIntent() == null || !getIntent().hasExtra("company_id")) {
            Toast.makeText(this, "Error: Company data missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        companyId = getIntent().getIntExtra("company_id", -1);

        initViews();
        setupToolbar();
        setupTranslations();
        loadCompanyData();
    }

    private void initViews() {
        ivCompanyLogo = findViewById(R.id.ivCompanyLogo);
        tvCompanyName = findViewById(R.id.tvCompanyName);
        tvLocation = findViewById(R.id.tvLocation);
        tvDescription = findViewById(R.id.tvDescription);
        tvAboutLabel = findViewById(R.id.tvAboutLabel);
        tvReviewsLabel = findViewById(R.id.tvReviewsLabel);
        tvNoReviews = findViewById(R.id.tvNoReviews);
        recyclerReviews = findViewById(R.id.recyclerReviews);
        progressBar = findViewById(R.id.progressBar);

        if (recyclerReviews != null) {
            recyclerReviews.setLayoutManager(new LinearLayoutManager(this));
            recyclerReviews.setHasFixedSize(true);
        }
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                // Safe Title Setting: Fallback to avoid NullPointerException
                String title = TranslationHelper.get(this, "company_details");
                getSupportActionBar().setTitle(title != null ? title : "Company Details");
            }
            // Use finish() directly for better compatibility with transitions
            toolbar.setNavigationOnClickListener(v -> finish());
        }
    }

    private void setupTranslations() {
        if (tvAboutLabel != null) tvAboutLabel.setText(TranslationHelper.get(this, "about_company"));
        if (tvReviewsLabel != null) tvReviewsLabel.setText(TranslationHelper.get(this, "reviews"));
        if (tvNoReviews != null) tvNoReviews.setText(TranslationHelper.get(this, "no_reviews_yet"));
    }

    private void loadCompanyData() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        // Mock data logic (Ensure it doesn't try to set text if ViewModel isn't ready)
        if (tvCompanyName != null) tvCompanyName.setText("Ethio Tech Solutions");
        if (tvLocation != null) tvLocation.setText("Addis Ababa, Ethiopia");
        if (tvDescription != null) tvDescription.setText("Leading tech company specializing in software solutions...");

        if (ivCompanyLogo != null) {
            Glide.with(this)
                    .load("https://via.placeholder.com/300")
                    .placeholder(R.drawable.ic_company_placeholder)
                    .error(R.drawable.ic_company_placeholder)
                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                    .centerCrop()
                    .into(ivCompanyLogo);
        }

        // Handle empty reviews state
        if (tvNoReviews != null) tvNoReviews.setVisibility(View.VISIBLE);
        if (recyclerReviews != null) recyclerReviews.setVisibility(View.GONE);
        if (progressBar != null) progressBar.setVisibility(View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Re-apply translations if user changed language in settings
        if (getSupportActionBar() != null) {
            String title = TranslationHelper.get(this, "company_details");
            getSupportActionBar().setTitle(title != null ? title : "Company Details");
        }
        setupTranslations();
    }

    // 2. Fixed Finish Logic: Ensures transitions play correctly across API levels
    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}