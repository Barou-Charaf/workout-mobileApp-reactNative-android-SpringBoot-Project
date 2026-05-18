package com.example.gymtracker.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;

import com.example.gymtracker.R;
import com.example.gymtracker.models.WorkoutPlan;
import com.example.gymtracker.models.WorkoutSession;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StartWorkoutSessionActivity extends BaseActivity {
    private Spinner planSpinner;
    private EditText durationInput;
    private EditText notesInput;
    private ProgressBar loading;
    private final List<WorkoutPlan> plans = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start_workout_session);
        initBase();
        planSpinner = findViewById(R.id.planSpinner);
        durationInput = findViewById(R.id.durationInput);
        notesInput = findViewById(R.id.notesInput);
        loading = findViewById(R.id.loading);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        MaterialButton saveButton = findViewById(R.id.saveSessionButton);
        saveButton.setOnClickListener(v -> saveSession());
        loadPlans();
    }

    private void loadPlans() {
        api.getWorkoutPlans().enqueue(new Callback<List<WorkoutPlan>>() {
            @Override
            public void onResponse(Call<List<WorkoutPlan>> call, Response<List<WorkoutPlan>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    plans.clear();
                    plans.addAll(response.body());
                    List<String> titles = new ArrayList<>();
                    for (WorkoutPlan plan : plans) {
                        titles.add(plan.title);
                    }
                    if (titles.isEmpty()) {
                        titles.add("No workout plans available");
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(StartWorkoutSessionActivity.this, R.layout.item_spinner, titles);
                    adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
                    planSpinner.setAdapter(adapter);
                } else {
                    toast("Could not load workout plans.");
                }
            }

            @Override
            public void onFailure(Call<List<WorkoutPlan>> call, Throwable t) {
                toast("Network error: " + t.getMessage());
            }
        });
    }

    private void saveSession() {
        String duration = durationInput.getText().toString().trim();
        if (plans.isEmpty()) {
            toast("Create a workout plan first.");
            return;
        }
        if (duration.isEmpty()) {
            toast("Enter session duration.");
            return;
        }

        WorkoutSession request = new WorkoutSession();
        request.workoutPlanId = plans.get(planSpinner.getSelectedItemPosition()).id;
        request.sessionDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        request.durationMinutes = Integer.parseInt(duration);
        request.notes = notesInput.getText().toString().trim();
        request.completed = true;
        setLoading(loading, true);
        api.createSession(request).enqueue(new Callback<WorkoutSession>() {
            @Override
            public void onResponse(Call<WorkoutSession> call, Response<WorkoutSession> response) {
                setLoading(loading, false);
                if (response.isSuccessful()) {
                    toast("Session saved.");
                    finish();
                } else {
                    toast("Could not save session.");
                }
            }

            @Override
            public void onFailure(Call<WorkoutSession> call, Throwable t) {
                setLoading(loading, false);
                toast("Network error: " + t.getMessage());
            }
        });
    }
}
