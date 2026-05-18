package com.example.gymtracker.activities;

import android.os.Bundle;

import com.example.gymtracker.R;
import com.google.android.material.button.MaterialButton;

public class HomeDashboardActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_dashboard);
        initBase();

        MaterialButton exercisesButton = findViewById(R.id.exercisesButton);
        MaterialButton plansButton = findViewById(R.id.plansButton);
        MaterialButton sessionButton = findViewById(R.id.sessionButton);
        MaterialButton progressButton = findViewById(R.id.progressButton);
        MaterialButton profileButton = findViewById(R.id.profileButton);
        MaterialButton aiCoachButton = findViewById(R.id.aiCoachButton);

        aiCoachButton.setOnClickListener(v -> goTo(AiCoachActivity.class));
        exercisesButton.setOnClickListener(v -> goTo(ExerciseListActivity.class));
        plansButton.setOnClickListener(v -> goTo(WorkoutPlansActivity.class));
        sessionButton.setOnClickListener(v -> goTo(StartWorkoutSessionActivity.class));
        progressButton.setOnClickListener(v -> goTo(ProgressTrackingActivity.class));
        profileButton.setOnClickListener(v -> goTo(ProfileActivity.class));
    }
}
