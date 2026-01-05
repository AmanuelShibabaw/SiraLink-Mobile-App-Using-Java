package com.siralink.app.ui.seeker;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.siralink.app.R;
import com.siralink.app.utils.LanguageManager;
import com.siralink.app.utils.TranslationHelper;
import de.hdodenhof.circleimageview.CircleImageView;
import com.bumptech.glide.Glide;

public class ProfileEditActivity extends AppCompatActivity {

    private CircleImageView ivProfilePhoto;
    private TextInputEditText etFullName, etPhone, etBio;
    private Button btnChangePhoto, btnSaveProfile;
    private ProgressBar progressBar;

    private Uri selectedImageUri;

    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    if (ivProfilePhoto != null && selectedImageUri != null) {
                        Glide.with(this)
                                .load(selectedImageUri)
                                .placeholder(R.drawable.ic_profile_placeholder)
                                .into(ivProfilePhoto);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageManager.setLocale(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_edit);

        initViews();
        setupToolbar();
        loadCurrentProfile();
        setupListeners();
    }

    private void initViews() {
        ivProfilePhoto = findViewById(R.id.ivProfilePhoto);
        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        etBio = findViewById(R.id.etBio);
        btnChangePhoto = findViewById(R.id.btnChangePhoto);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        progressBar = findViewById(R.id.progressBar); // Now safe to use
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle(TranslationHelper.get(this, "edit_profile"));
            }
            toolbar.setNavigationOnClickListener(v -> finish());
        }
    }

    private void setupListeners() {
        if (btnChangePhoto != null) {
            btnChangePhoto.setOnClickListener(v -> openImagePicker());
        }

        if (btnSaveProfile != null) {
            btnSaveProfile.setOnClickListener(v -> {
                String fullName = etFullName != null ? etFullName.getText().toString().trim() : "";

                if (fullName.isEmpty()) {
                    Toast.makeText(this, TranslationHelper.get(this, "full_name_required"), Toast.LENGTH_SHORT).show();
                    return;
                }

                // Simulate loading
                if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

                // Success feedback
                Toast.makeText(this, TranslationHelper.get(this, "profile_saved"), Toast.LENGTH_LONG).show();
                finish();
            });
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void loadCurrentProfile() {
        // Implementation for loading existing data goes here
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(TranslationHelper.get(this, "edit_profile"));
        }
        if (btnChangePhoto != null) btnChangePhoto.setText(TranslationHelper.get(this, "change_photo"));
        if (btnSaveProfile != null) btnSaveProfile.setText(TranslationHelper.get(this, "save_profile"));
    }
}