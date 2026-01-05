package com.siralink.app.ui.employer;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.siralink.app.R;
import com.siralink.app.utils.LanguageManager;
import com.siralink.app.utils.TranslationHelper;

public class PaymentPlanActivity extends AppCompatActivity {

    private RadioGroup rgPlans;
    private RadioButton rbFree, rbPro, rbEnterprise;
    private Button btnCancel, btnProceed;
    private TextView tvTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Ensure language is set before views are created
        LanguageManager.setLocale(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_payment_selection);

        initViews();
        setupTranslations();
        setupListeners();
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tvTitle);
        rgPlans = findViewById(R.id.rgPlans);
        rbFree = findViewById(R.id.rbFree);
        rbPro = findViewById(R.id.rbPro);
        rbEnterprise = findViewById(R.id.rbEnterprise);
        btnCancel = findViewById(R.id.btnCancel);
        btnProceed = findViewById(R.id.btnProceed);
    }

    private void setupTranslations() {
        // Use TranslationHelper to handle language switching for all views
        if (tvTitle != null) {
            tvTitle.setText(TranslationHelper.get(this, "choose_payment_plan"));
        }
        if (rbFree != null) {
            rbFree.setText(TranslationHelper.get(this, "free_plan"));
        }
        if (rbPro != null) {
            rbPro.setText(TranslationHelper.get(this, "pro_plan"));
        }
        if (rbEnterprise != null) {
            rbEnterprise.setText(TranslationHelper.get(this, "enterprise_plan"));
        }
        if (btnCancel != null) {
            btnCancel.setText(TranslationHelper.get(this, "cancel"));
        }
        if (btnProceed != null) {
            btnProceed.setText(TranslationHelper.get(this, "proceed"));
        }
    }

    private void setupListeners() {
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> finish());
        }

        if (btnProceed != null) {
            btnProceed.setOnClickListener(v -> {
                if (rgPlans == null) return;

                int selectedId = rgPlans.getCheckedRadioButtonId();
                if (selectedId == -1) {
                    // Safety check if nothing is selected
                    String errorMsg = TranslationHelper.get(this, "please_select_plan");
                    Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show();
                    return;
                }

                // Proceed with the selected plan logic
                handlePlanSelection(selectedId);
            });
        }
    }

    private void handlePlanSelection(int selectedId) {
        String planName = "";
        if (selectedId == R.id.rbFree) planName = "Free";
        else if (selectedId == R.id.rbPro) planName = "Pro";
        else if (selectedId == R.id.rbEnterprise) planName = "Enterprise";

        // Logic to move to next screen or update database
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh translations in case language changed in background
        setupTranslations();
    }
}