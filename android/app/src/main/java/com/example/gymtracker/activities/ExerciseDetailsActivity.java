package com.example.gymtracker.activities;

import android.os.Bundle;
import android.content.Intent;
import android.widget.TextView;

import com.example.gymtracker.R;
import com.example.gymtracker.models.Exercise;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExerciseDetailsActivity extends BaseActivity {
    private long exerciseId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercise_details);
        initBase();
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        exerciseId = getIntent().getLongExtra("exercise_id", -1);
        findViewById(R.id.editExerciseButton).setOnClickListener(v -> {
            Intent intent = new Intent(this, EditExerciseActivity.class);
            intent.putExtra("exercise_id", exerciseId);
            startActivity(intent);
        });
        findViewById(R.id.deleteExerciseButton).setOnClickListener(v -> deleteExercise());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExercise();
    }

    private void loadExercise() {
        api.getExercise(exerciseId).enqueue(new Callback<Exercise>() {
            @Override
            public void onResponse(Call<Exercise> call, Response<Exercise> response) {
                if (response.isSuccessful() && response.body() != null) {
                    bind(response.body());
                } else {
                    toast("Exercise not found.");
                }
            }

            @Override
            public void onFailure(Call<Exercise> call, Throwable t) {
                toast("Network error: " + t.getMessage());
            }
        });
    }

    private void deleteExercise() {
        api.deleteExercise(exerciseId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    toast("Exercise deleted.");
                    finish();
                } else {
                    toast("Could not delete exercise. It may be used in a plan.");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                toast("Network error: " + t.getMessage());
            }
        });
    }

    private void bind(Exercise exercise) {
        ((TextView) findViewById(R.id.exerciseName)).setText(exercise.name);
        ((TextView) findViewById(R.id.exerciseMeta)).setText(exercise.muscleGroup + " | " + exercise.difficultyLevel);
        ((TextView) findViewById(R.id.exerciseDescription)).setText(exercise.description == null ? "" : exercise.description);
    }
}
