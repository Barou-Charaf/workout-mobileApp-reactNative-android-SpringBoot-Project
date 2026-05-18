package com.example.gymtracker.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.gymtracker.R;
import com.example.gymtracker.models.AuthModels.AuthResponse;
import com.example.gymtracker.models.AuthModels.GoogleAuthRequest;
import com.example.gymtracker.models.AuthModels.LoginRequest;
import com.example.gymtracker.utils.Constants;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.material.button.MaterialButton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends BaseActivity {
    private static final int GOOGLE_SIGN_IN_REQUEST = 7001;
    private EditText emailInput;
    private EditText passwordInput;
    private ProgressBar loading;
    private GoogleSignInClient googleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        initBase();

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loading = findViewById(R.id.loading);
        MaterialButton loginButton = findViewById(R.id.loginButton);
        MaterialButton googleLoginButton = findViewById(R.id.googleLoginButton);
        TextView registerLink = findViewById(R.id.registerLink);

        GoogleSignInOptions googleSignInOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(Constants.GOOGLE_WEB_CLIENT_ID)
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, googleSignInOptions);

        loginButton.setOnClickListener(v -> login());
        googleLoginButton.setOnClickListener(v -> startActivityForResult(googleSignInClient.getSignInIntent(), GOOGLE_SIGN_IN_REQUEST));
        registerLink.setOnClickListener(v -> goTo(RegisterActivity.class));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GOOGLE_SIGN_IN_REQUEST) {
            try {
                GoogleSignInAccount account = GoogleSignIn.getSignedInAccountFromIntent(data).getResult(ApiException.class);
                loginWithGoogle(account);
            } catch (ApiException ex) {
                toast("Google sign-in needs a valid Web Client ID.");
            }
        }
    }

    private void login() {
        setLoading(loading, true);
        LoginRequest request = new LoginRequest(emailInput.getText().toString().trim(), passwordInput.getText().toString());
        api.login(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                setLoading(loading, false);
                if (response.isSuccessful() && response.body() != null) {
                    sessionManager.saveSession(response.body().token, response.body().user);
                    goTo(HomeDashboardActivity.class);
                    finish();
                } else {
                    toast("Login failed. Check your email and password.");
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                setLoading(loading, false);
                toast("Network error: " + t.getMessage());
            }
        });
    }

    private void loginWithGoogle(GoogleSignInAccount account) {
        if (account == null || account.getEmail() == null) {
            toast("Google account email is required.");
            return;
        }
        setLoading(loading, true);
        GoogleAuthRequest request = new GoogleAuthRequest(account.getIdToken(), account.getEmail(), account.getDisplayName());
        api.googleLogin(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                setLoading(loading, false);
                if (response.isSuccessful() && response.body() != null) {
                    sessionManager.saveSession(response.body().token, response.body().user);
                    goTo(HomeDashboardActivity.class);
                    finish();
                } else {
                    toast("Google login failed.");
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                setLoading(loading, false);
                toast("Network error: " + t.getMessage());
            }
        });
    }
}
