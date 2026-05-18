package com.example.gymtracker.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.gymtracker.R;
import com.example.gymtracker.models.AiModels.AiPlanRequest;
import com.example.gymtracker.models.WorkoutExercise;
import com.example.gymtracker.models.WorkoutPlan;
import com.google.android.material.button.MaterialButton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AiCoachActivity extends BaseActivity {
    private EditText promptInput;
    private ProgressBar loading;
    private LinearLayout resultContainer;
    private TextView resultTitle;
    private TextView resultDescription;
    private TextView resultExercises;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_coach);
        initBase();

        promptInput = findViewById(R.id.promptInput);
        loading = findViewById(R.id.loading);
        resultContainer = findViewById(R.id.resultContainer);
        resultTitle = findViewById(R.id.resultTitle);
        resultDescription = findViewById(R.id.resultDescription);
        resultExercises = findViewById(R.id.resultExercises);
        MaterialButton createButton = findViewById(R.id.createAiPlanButton);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        createButton.setOnClickListener(v -> createPlanWithAi());
    }

    private void createPlanWithAi() {
        String prompt = promptInput.getText().toString().trim();
        if (prompt.length() < 12) {
            toast("Describe the workout you want.");
            return;
        }

        resultContainer.setVisibility(View.GONE);
        setLoading(loading, true);
        api.generateWorkoutPlan(new AiPlanRequest(prompt)).enqueue(new Callback<WorkoutPlan>() {
            @Override
            public void onResponse(Call<WorkoutPlan> call, Response<WorkoutPlan> response) {
                setLoading(loading, false);
                if (response.isSuccessful() && response.body() != null) {
                    bindResult(response.body());
                    toast("AI workout plan created.");
                } else {
                    toast("AI could not create the plan. Check backend logs.");
                }
            }

            @Override
            public void onFailure(Call<WorkoutPlan> call, Throwable t) {
                setLoading(loading, false);
                toast("Network error: " + t.getMessage());
            }
        });
    }

    private void bindResult(WorkoutPlan plan) {
        resultTitle.setText(plan.title);
        resultDescription.setText(plan.description == null ? "" : plan.description);
        StringBuilder builder = new StringBuilder();
        if (plan.exercises != null) {
            for (WorkoutExercise item : plan.exercises) {
                builder.append(item.exerciseName)
                        .append("  |  ")
                        .append(item.sets)
                        .append("x")
                        .append(item.reps)
                        .append("  |  ")
                        .append(item.muscleGroup)
                        .append("\n");
            }
        }
        resultExercises.setText(builder.toString().trim());
        resultContainer.setVisibility(View.VISIBLE);
    }
}
