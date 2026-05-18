package com.example.gymtracker.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.gymtracker.models.UserModel;

public class SessionManager {
    private static final String PREFS = "gym_tracker_prefs";
    private static final String TOKEN = "token";
    private static final String EMAIL = "email";
    private static final String FULL_NAME = "full_name";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void saveSession(String token, UserModel user) {
        preferences.edit()
                .putString(TOKEN, token)
                .putString(EMAIL, user != null ? user.email : "")
                .putString(FULL_NAME, user != null ? user.fullName : "")
                .apply();
    }

    public String getToken() {
        return preferences.getString(TOKEN, null);
    }

    public String getEmail() {
        return preferences.getString(EMAIL, "");
    }

    public String getFullName() {
        return preferences.getString(FULL_NAME, "");
    }

    public boolean isLoggedIn() {
        return getToken() != null;
    }

    public void clear() {
        preferences.edit().clear().apply();
    }
}
