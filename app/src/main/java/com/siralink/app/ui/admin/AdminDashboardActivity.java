// ui/admin/AdminDashboardActivity.java
package com.siralink.app.ui.admin;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.siralink.app.R;
import com.siralink.app.utils.LanguageManager;
import com.siralink.app.utils.SharedPrefManager;
import com.siralink.app.utils.TranslationHelper;

public class AdminDashboardActivity extends AppCompatActivity {

    private RecyclerView recyclerUsers, recyclerJobs, recyclerReports;
    private TextView tvUsersEmpty, tvJobsEmpty, tvReportsEmpty;
    private ProgressBar progressBar;

    private MenuItem languageMenuItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageManager.setLocale(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        initViews();
        setupToolbar();
        loadData();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerUsers = findViewById(R.id.recyclerUsers);
        recyclerJobs = findViewById(R.id.recyclerJobs);
        recyclerReports = findViewById(R.id.recyclerReports);

        tvUsersEmpty = findViewById(R.id.tvUsersEmpty);
        tvJobsEmpty = findViewById(R.id.tvJobsEmpty);
        tvReportsEmpty = findViewById(R.id.tvReportsEmpty);

        progressBar = findViewById(R.id.progressBar);

        // Safe RecyclerView setup
        setupRecyclerView(recyclerUsers);
        setupRecyclerView(recyclerJobs);
        setupRecyclerView(recyclerReports);

        // Hide empty views initially
        setEmptyState(tvUsersEmpty, false);
        setEmptyState(tvJobsEmpty, false);
        setEmptyState(tvReportsEmpty, false);
    }

    private void setupRecyclerView(RecyclerView recyclerView) {
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setHasFixedSize(true);
        }
    }

    private void setEmptyState(TextView emptyView, boolean visible) {
        if (emptyView != null) {
            emptyView.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar == null) return;

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(TranslationHelper.get(this, "admin_dashboard"));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void loadData() {
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }

        // TODO: Replace with real ViewModel + API calls
        // Mock data for now

        // Simulate no users, jobs, reports
        setEmptyState(tvUsersEmpty, true);
        setEmptyState(tvJobsEmpty, true);
        setEmptyState(tvReportsEmpty, true);

        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_language, menu);

        MenuItem logoutItem = menu.findItem(R.id.action_logout);
        if (logoutItem != null) {
            logoutItem.setVisible(true); // Show logout for admin
        }

        languageMenuItem = menu.findItem(R.id.action_toggle_language);
        updateLanguageMenuText();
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
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void updateLanguageMenuText() {
        if (languageMenuItem == null) return;
        String currentLang = SharedPrefManager.getInstance(this).getLanguage();
        if (currentLang == null || currentLang.equals("en")) {
            languageMenuItem.setTitle("አማርኛ");
        } else {
            languageMenuItem.setTitle("English");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateLanguageMenuText();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(TranslationHelper.get(this, "admin_dashboard"));
        }
    }
}