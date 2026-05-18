package com.example.gymtracker.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.gymtracker.R;
import com.example.gymtracker.models.AuthModels.AuthResponse;
import com.example.gymtracker.models.AuthModels.GoogleAuthRequest;
import com.example.gymtracker.models.AuthModels.MessageResponse;
import com.example.gymtracker.models.AuthModels.RegisterRequest;
import com.example.gymtracker.models.AuthModels.VerifyRegisterRequest;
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

public class RegisterActivity extends BaseActivity {
    private static final int GOOGLE_SIGN_IN_REQUEST = 7002;
    private EditText nameInput;
    private EditText emailInput;
    private EditText passwordInput;
    private EditText codeInput;
    private ProgressBar loading;
    private GoogleSignInClient googleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        initBase();

        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        codeInput = findViewById(R.id.codeInput);
        loading = findViewById(R.id.loading);
        MaterialButton sendCodeButton = findViewById(R.id.sendCodeButton);
        MaterialButton registerButton = findViewById(R.id.registerButton);
        MaterialButton googleRegisterButton = findViewById(R.id.googleRegisterButton);
        TextView loginLink = findViewById(R.id.loginLink);

        GoogleSignInOptions googleSignInOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(Constants.GOOGLE_WEB_CLIENT_ID)
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, googleSignInOptions);

        sendCodeButton.setOnClickListener(v -> requestCode());
        registerButton.setOnClickListener(v -> verifyAndRegister());
        googleRegisterButton.setOnClickListener(v -> startActivityForResult(googleSignInClient.getSignInIntent(), GOOGLE_SIGN_IN_REQUEST));
        loginLink.setOnClickListener(v -> finish());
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

    private void requestCode() {
        RegisterRequest request = buildRegisterRequest();
        if (request == null) {
            return;
        }
        setLoading(loading, true);
        api.requestRegisterCode(request).enqueue(new Callback<MessageResponse>() {
            @Override
            public void onResponse(Call<MessageResponse> call, Response<MessageResponse> response) {
                setLoading(loading, false);
                if (response.isSuccessful()) {
                    toast("Verification code sent. Check your email or backend console.");
                } else {
                    toast("Could not send verification code.");
                }
            }

            @Override
            public void onFailure(Call<MessageResponse> call, Throwable t) {
                setLoading(loading, false);
                toast("Network error: " + t.getMessage());
            }
        });
    }

    private void verifyAndRegister() {
        RegisterRequest baseRequest = buildRegisterRequest();
        String code = codeInput.getText().toString().trim();
        if (baseRequest == null) {
            return;
        }
        if (code.isEmpty()) {
            toast("Enter the verification code.");
            return;
        }
        setLoading(loading, true);
        VerifyRegisterRequest request = new VerifyRegisterRequest(baseRequest.fullName, baseRequest.email, baseRequest.password, code);
        api.verifyRegister(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                setLoading(loading, false);
                if (response.isSuccessful() && response.body() != null) {
                    sessionManager.saveSession(response.body().token, response.body().user);
                    goTo(HomeDashboardActivity.class);
                    finish();
                } else {
                    toast("Invalid code or registration failed.");
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                setLoading(loading, false);
                toast("Network error: " + t.getMessage());
            }
        });
    }

    private RegisterRequest buildRegisterRequest() {
        String fullName = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        if (fullName.isEmpty() || email.isEmpty() || password.length() < 6) {
            toast("Enter name, email, and a 6+ character password.");
            return null;
        }
        return new RegisterRequest(fullName, email, password);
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
                    toast("Google registration failed.");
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
