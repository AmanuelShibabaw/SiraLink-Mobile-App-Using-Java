package com.siralink.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import com.siralink.app.R;
import com.siralink.app.ui.employer.EmployerDashboardActivity;
import com.siralink.app.ui.seeker.SeekerMainActivity;
import com.siralink.app.utils.AppConstants;
import com.siralink.app.utils.LanguageManager;
import com.siralink.app.utils.SharedPrefManager;
import com.siralink.app.utils.TranslationHelper;

public class RegisterActivity extends AppCompatActivity {

    private EditText etEmail, etPassword, etConfirmPassword;
    private RadioGroup rgRole;
    private Button btnRegister;
    private ProgressBar progressBar;
    private AuthViewModel authViewModel;
    private MenuItem languageMenuItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Set locale before view creation
        LanguageManager.setLocale(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initViews();
        setupToolbar();
        setupViewModel();
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        rgRole = findViewById(R.id.rgRole);
        btnRegister = findViewById(R.id.btnRegister);
        progressBar = findViewById(R.id.progressBar);

        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(TranslationHelper.get(this, "create_account"));
        }

        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupViewModel() {
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        authViewModel.getRegisterResult().observe(this, result -> {
            if (result == null) return;

            // 1. Handle Loading State
            if (result.isLoading()) {
                progressBar.setVisibility(View.VISIBLE);
                btnRegister.setEnabled(false);
                return;
            }

            // 2. Hide loader for both Success and Error
            progressBar.setVisibility(View.GONE);
            btnRegister.setEnabled(true);

            if (result.isSuccess()) {
                Toast.makeText(this, TranslationHelper.get(this, "registration_success"), Toast.LENGTH_SHORT).show();
                redirectBasedOnRole();
            } else {
                // 3. Handle Error gracefully (Show message, stay on screen)
                String errorMsg = result.getMessage() != null ? result.getMessage() : "Registration failed";
                Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void attemptRegister() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirmPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, TranslationHelper.get(this, "fill_all_fields"), Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirm)) {
            Toast.makeText(this, TranslationHelper.get(this, "passwords_no_match"), Toast.LENGTH_SHORT).show();
            return;
        }

        int checkedId = rgRole.getCheckedRadioButtonId();
        String role = (checkedId == R.id.rbSeeker) ? AppConstants.ROLE_SEEKER : AppConstants.ROLE_EMPLOYER;

        // The loading state is now handled inside the Repository/ViewModel
        authViewModel.register(email, password, role);
    }

    private void redirectBasedOnRole() {
        String role = SharedPrefManager.getInstance(this).getUserRole();

        // Safety check to prevent NullPointerException
        if (role == null) {
            Toast.makeText(this, "Error: User role not found. Please log in.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent;
        if (AppConstants.ROLE_SEEKER.equalsIgnoreCase(role)) {
            intent = new Intent(this, SeekerMainActivity.class);
        } else {
            intent = new Intent(this, EmployerDashboardActivity.class);
        }

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // --- LANGUAGE MENU MANAGEMENT ---

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_language, menu);

        MenuItem logoutItem = menu.findItem(R.id.action_logout);
        if (logoutItem != null) logoutItem.setVisible(false);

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
        return super.onOptionsItemSelected(item);
    }

    private void updateLanguageMenuText() {
        if (languageMenuItem == null) return;
        String currentLang = SharedPrefManager.getInstance(this).getLanguage();
        languageMenuItem.setTitle((currentLang == null || currentLang.equals("en")) ? "አማርኛ" : "English");
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateLanguageMenuText();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(TranslationHelper.get(this, "create_account"));
        }
    }
}