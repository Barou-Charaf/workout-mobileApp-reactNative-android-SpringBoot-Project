package com.example.gymtracker.activities;

import android.os.Bundle;
import android.widget.TextView;

import com.example.gymtracker.R;
import com.google.android.material.button.MaterialButton;

public class ProfileActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        initBase();
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.profileName)).setText(sessionManager.getFullName());
        ((TextView) findViewById(R.id.profileEmail)).setText(sessionManager.getEmail());
        MaterialButton logoutButton = findViewById(R.id.logoutButton);
        logoutButton.setOnClickListener(v -> {
            sessionManager.clear();
            goTo(LoginActivity.class);
            finishAffinity();
        });
    }
}
