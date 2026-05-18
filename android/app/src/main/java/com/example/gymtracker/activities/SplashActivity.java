package com.example.gymtracker.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import com.example.gymtracker.R;

public class SplashActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        initBase();
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            goTo(sessionManager.isLoggedIn() ? HomeDashboardActivity.class : LoginActivity.class);
            finish();
        }, 800);
    }
}
