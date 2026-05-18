package com.example.gymtracker.activities;

import android.content.Intent;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gymtracker.api.ApiService;
import com.example.gymtracker.api.RetrofitClient;
import com.example.gymtracker.utils.SessionManager;

public abstract class BaseActivity extends AppCompatActivity {
    protected ApiService api;
    protected SessionManager sessionManager;

    protected void initBase() {
        sessionManager = new SessionManager(this);
        api = RetrofitClient.getApiService(this);
    }

    protected void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    protected void setLoading(ProgressBar progressBar, boolean loading) {
        if (progressBar != null) {
            progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        }
    }

    protected void goTo(Class<?> cls) {
        startActivity(new Intent(this, cls));
    }
}
