package com.example.gymtracker.activities;

import android.os.Bundle;
import android.graphics.Typeface;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.gymtracker.R;
import com.example.gymtracker.models.WorkoutExercise;
import com.example.gymtracker.models.WorkoutPlan;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WorkoutPlanDetailsActivity extends BaseActivity {
    private LinearLayout exerciseContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout_plan_details);
        initBase();
        exerciseContainer = findViewById(R.id.exerciseContainer);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        long planId = getIntent().getLongExtra("plan_id", -1);
        api.getWorkoutPlan(planId).enqueue(new Callback<WorkoutPlan>() {
            @Override
            public void onResponse(Call<WorkoutPlan> call, Response<WorkoutPlan> response) {
                if (response.isSuccessful() && response.body() != null) {
                    bind(response.body());
                } else {
                    toast("Plan not found.");
                }
            }

            @Override
            public void onFailure(Call<WorkoutPlan> call, Throwable t) {
                toast("Network error: " + t.getMessage());
            }
        });
    }

    private void bind(WorkoutPlan plan) {
        ((TextView) findViewById(R.id.planTitle)).setText(plan.title);
        ((TextView) findViewById(R.id.planDescription)).setText(plan.description == null ? "" : plan.description);
        exerciseContainer.removeAllViews();
        if (plan.exercises == null || plan.exercises.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No exercises added yet.");
            empty.setTextColor(getColor(R.color.text_secondary));
            exerciseContainer.addView(empty);
            return;
        }
        for (WorkoutExercise item : plan.exercises) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setBackgroundResource(R.drawable.bg_metric);
            row.setPadding(16, 14, 16, 14);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 12);
            row.setLayoutParams(params);

            TextView name = new TextView(this);
            name.setText(item.exerciseName);
            name.setTextColor(getColor(R.color.text_primary));
            name.setTextSize(16);
            name.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

            TextView meta = new TextView(this);
            meta.setText(item.sets + " sets  |  " + item.reps + " reps  |  " + item.weight + " kg  |  " + item.restTimeSeconds + " sec rest");
            meta.setTextColor(getColor(R.color.text_secondary));
            meta.setTextSize(13);
            meta.setPadding(0, 6, 0, 0);

            row.addView(name);
            row.addView(meta);
            exerciseContainer.addView(row);
        }
    }
}
