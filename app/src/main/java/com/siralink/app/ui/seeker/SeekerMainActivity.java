package com.siralink.app.ui.seeker;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.siralink.app.R;
import com.siralink.app.ui.auth.LoginActivity;
import com.siralink.app.utils.LanguageManager;
import com.siralink.app.utils.SharedPrefManager;
import com.siralink.app.utils.TranslationHelper;

public class SeekerMainActivity extends AppCompatActivity {

    private MenuItem languageMenuItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Set locale before super.onCreate to ensure layout inflation uses correct direction
        LanguageManager.setLocale(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seeker_main);

        setupToolbar();

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new SeekerHomeFragment())
                    .commit();
        }
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                // Dynamically set title from TranslationHelper
                getSupportActionBar().setTitle(TranslationHelper.get(this, "app_name"));
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_seeker_main, menu);
        languageMenuItem = menu.findItem(R.id.action_toggle_language);
        MenuItem logoutMenuItem = menu.findItem(R.id.action_logout);

        // Translate the static Logout menu item
        if (logoutMenuItem != null) {
            logoutMenuItem.setTitle(TranslationHelper.get(this, "logout"));
        }

        updateLanguageMenuText();
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.action_toggle_language) {
            toggleLanguage();
            return true;
        }

        if (itemId == R.id.action_logout) {
            handleLogout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void toggleLanguage() {
        String currentLang = SharedPrefManager.getInstance(this).getLanguage();
        if (currentLang == null) currentLang = "en";

        String newLang = currentLang.equals("en") ? "am" : "en";
        SharedPrefManager.getInstance(this).saveLanguage(newLang);

        // Re-apply locale to the current context
        LanguageManager.setLocale(this);

        String message = newLang.equals("am") ? "ቋንቋ ወደ አማርኛ ተቀይሯል" : "Language changed to English";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

        // Restart activity to refresh all strings and UI directions
        recreate();
    }

    private void handleLogout() {
        SharedPrefManager.getInstance(this).logout();
        Toast.makeText(this, TranslationHelper.get(this, "logged_out"), Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void updateLanguageMenuText() {
        if (languageMenuItem == null) return;

        String currentLang = SharedPrefManager.getInstance(this).getLanguage();
        if (currentLang == null) currentLang = "en";

        // If currently in Amharic, show "English" as the option to switch to.
        if (currentLang.equals("am")) {
            languageMenuItem.setTitle("English");
        } else {
            languageMenuItem.setTitle("አማርኛ");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Ensure title is correct if returning from another activity where language changed
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(TranslationHelper.get(this, "app_name"));
        }
    }
}