// ui/auth/LoginActivity.java
package com.siralink.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;

import com.siralink.app.R;
import com.siralink.app.ui.employer.EmployerDashboardActivity;
import com.siralink.app.ui.seeker.SeekerMainActivity;
import com.siralink.app.utils.AppConstants;
import com.siralink.app.utils.LanguageManager;
import com.siralink.app.utils.NetworkResult;
import com.siralink.app.utils.SharedPrefManager;
import com.siralink.app.utils.TranslationHelper;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvTitle, tvRegister;
    private ProgressBar progressBar;
    private AuthViewModel authViewModel;

    private MenuItem languageMenuItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageManager.setLocale(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Auto redirect if already logged in
        if (SharedPrefManager.getInstance(this).isLoggedIn()) {
            redirectBasedOnRole();
            finish();
            return;
        }

        initViews();
        setupViewModel();
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tvTitle);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        progressBar = findViewById(R.id.progressBar);

        btnLogin.setOnClickListener(v -> attemptLogin());

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void setupViewModel() {
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        authViewModel.getLoginResult().observe(this, result -> {
            if (result == null) return;

            // ✅ HANDLE LOADING STATE (no error toast)
            if (!result.isSuccess() && result.getMessage() == null) {
                progressBar.setVisibility(View.VISIBLE);
                btnLogin.setEnabled(false);
                return;
            }

            // SUCCESS or ERROR → stop loading
            progressBar.setVisibility(View.GONE);
            btnLogin.setEnabled(true);

            if (result.isSuccess()) {
                Log.d("LOGIN_SUCCESS", "User logged in successfully");

                Toast.makeText(
                        this,
                        TranslationHelper.get(this, "login_success"),
                        Toast.LENGTH_SHORT
                ).show();

                redirectBasedOnRole();
            } else {
                String message = result.getMessage();
                if (message == null || message.trim().isEmpty()) {
                    message = "Login failed. Please try again.";
                }

                Log.e("LOGIN_ERROR", message);
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(
                    this,
                    TranslationHelper.get(this, "please_fill_fields"),
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Log.d("API_LOGIN", "Attempting login with email: " + email);

        progressBar.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);

        authViewModel.login(email, password);
    }

    private void redirectBasedOnRole() {
        String role = SharedPrefManager.getInstance(this).getUserRole();

        Intent intent = AppConstants.ROLE_SEEKER.equals(role)
                ? new Intent(this, SeekerMainActivity.class)
                : new Intent(this, EmployerDashboardActivity.class);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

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
        languageMenuItem.setTitle(
                (currentLang == null || currentLang.equals("en")) ? "አማርኛ" : "English"
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateLanguageMenuText();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(
                    TranslationHelper.get(this, "welcome_back")
            );
        }
    }
}
