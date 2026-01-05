// LandingActivity.java
package com.siralink.app.ui.auth;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.siralink.app.R;
import com.siralink.app.utils.LanguageManager;
import com.siralink.app.utils.SharedPrefManager;

public class LandingActivity extends AppCompatActivity {

    private View ivLogo, tvTitleAm, tvTitleEn, tvTagline, btnGetStarted;

    private MenuItem languageMenuItem;

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_language, menu);

        // Hide logout if not logged in (for auth screens)
        MenuItem logoutItem = menu.findItem(R.id.action_logout);
        if (logoutItem != null) {
            logoutItem.setVisible(SharedPrefManager.getInstance(this).isLoggedIn());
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
            recreate(); // Refresh current screen with new language + theme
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
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_landing);

        ivLogo = findViewById(R.id.ivLogo);
        tvTitleAm = findViewById(R.id.tvTitleAm);
        tvTitleEn = findViewById(R.id.tvTitleEn);
        tvTagline = findViewById(R.id.tvTagline);
        btnGetStarted = findViewById(R.id.btnGetStarted);

        startAnimations();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        btnGetStarted.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void startAnimations() {
        // Logo fade + slide
        animateView(ivLogo, 300);

        // Titles with delay
        animateView(tvTitleAm, 600);
        animateView(tvTitleEn, 900);
        animateView(tvTagline, 1200);

        // Button with scale bounce
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(btnGetStarted, "scaleX", 0.8f, 1.0f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(btnGetStarted, "scaleY", 0.8f, 1.0f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(btnGetStarted, "alpha", 0.0f, 1.0f);

        AnimatorSet buttonSet = new AnimatorSet();
        buttonSet.playTogether(scaleX, scaleY, alpha);
        buttonSet.setDuration(1000);
        buttonSet.setStartDelay(1500);
        buttonSet.start();
    }

    private void animateView(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(50f);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(800)
                .setStartDelay(delay)
                .start();
    }
}