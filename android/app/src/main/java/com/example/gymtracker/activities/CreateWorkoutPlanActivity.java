package com.example.gymtracker.activities;

import android.os.Bundle;
import android.graphics.Typeface;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import com.example.gymtracker.R;
import com.example.gymtracker.models.Exercise;
import com.example.gymtracker.models.WorkoutExercise;
import com.example.gymtracker.models.WorkoutPlan;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateWorkoutPlanActivity extends BaseActivity {
    private EditText titleInput;
    private EditText descriptionInput;
    private EditText setsInput;
    private EditText repsInput;
    private EditText weightInput;
    private EditText restInput;
    private Spinner exerciseSpinner;
    private LinearLayout exerciseSelectionContainer;
    private ProgressBar loading;
    private final List<Exercise> exercises = new ArrayList<>();
    private final List<Exercise> selectedExercises = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_workout_plan);
        initBase();

        titleInput = findViewById(R.id.titleInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        setsInput = findViewById(R.id.setsInput);
        repsInput = findViewById(R.id.repsInput);
        weightInput = findViewById(R.id.weightInput);
        restInput = findViewById(R.id.restInput);
        exerciseSpinner = findViewById(R.id.exerciseSpinner);
        exerciseSelectionContainer = findViewById(R.id.exerciseSelectionContainer);
        loading = findViewById(R.id.loading);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        MaterialButton addExerciseButton = findViewById(R.id.addExerciseToPlanButton);
        addExerciseButton.setOnClickListener(v -> addSelectedExercise());
        MaterialButton saveButton = findViewById(R.id.savePlanButton);
        saveButton.setOnClickListener(v -> createPlan());
        loadExercises();
    }

    private void loadExercises() {
        api.getExercises().enqueue(new Callback<List<Exercise>>() {
            @Override
            public void onResponse(Call<List<Exercise>> call, Response<List<Exercise>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    exercises.clear();
                    exercises.addAll(response.body());
                    renderExerciseChoices();
                } else {
                    toast("Could not load exercises.");
                }
            }

            @Override
            public void onFailure(Call<List<Exercise>> call, Throwable t) {
                toast("Network error: " + t.getMessage());
            }
        });
    }

    private void renderExerciseChoices() {
        List<String> names = new ArrayList<>();
        if (exercises.isEmpty()) {
            names.add("No exercises yet");
        } else {
            for (Exercise exercise : exercises) {
                names.add(exercise.name + "  |  " + exercise.muscleGroup);
            }
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.item_spinner, names);
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        exerciseSpinner.setAdapter(adapter);
        renderSelectedExercises();
    }

    private void addSelectedExercise() {
        if (exercises.isEmpty()) {
            toast("Add exercises to your library first.");
            return;
        }
        Exercise exercise = exercises.get(exerciseSpinner.getSelectedItemPosition());
        for (Exercise selected : selectedExercises) {
            if (selected.id.equals(exercise.id)) {
                toast("Exercise already added to this plan.");
                return;
            }
        }
        selectedExercises.add(exercise);
        renderSelectedExercises();
    }

    private void renderSelectedExercises() {
        exerciseSelectionContainer.removeAllViews();
        if (selectedExercises.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No exercises selected yet.");
            empty.setTextColor(getColor(R.color.text_secondary));
            empty.setTextSize(14);
            empty.setPadding(0, 10, 0, 10);
            exerciseSelectionContainer.addView(empty);
            return;
        }

        for (int i = 0; i < selectedExercises.size(); i++) {
            Exercise exercise = selectedExercises.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setBackgroundResource(R.drawable.bg_metric);
            row.setPadding(14, 12, 14, 12);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            rowParams.setMargins(0, 0, 0, 10);
            row.setLayoutParams(rowParams);

            TextView info = new TextView(this);
            info.setText(exercise.name + "\n" + exercise.muscleGroup + "  |  " + exercise.difficultyLevel);
            info.setTextColor(getColor(R.color.text_primary));
            info.setTextSize(15);
            info.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            info.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

            TextView remove = new TextView(this);
            remove.setText("Remove");
            remove.setTextColor(getColor(R.color.accent_orange));
            remove.setTextSize(13);
            remove.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            int index = i;
            remove.setOnClickListener(v -> {
                selectedExercises.remove(index);
                renderSelectedExercises();
            });

            row.addView(info);
            row.addView(remove);
            exerciseSelectionContainer.addView(row);
        }
    }

    private void createPlan() {
        String title = titleInput.getText().toString().trim();
        if (title.isEmpty()) {
            toast("Enter a plan title.");
            return;
        }
        if (selectedExercises.isEmpty()) {
            toast("Choose at least one exercise.");
            return;
        }

        setLoading(loading, true);
        WorkoutPlan request = new WorkoutPlan(title, descriptionInput.getText().toString().trim());
        api.createWorkoutPlan(request).enqueue(new Callback<WorkoutPlan>() {
            @Override
            public void onResponse(Call<WorkoutPlan> call, Response<WorkoutPlan> response) {
                if (response.isSuccessful() && response.body() != null && response.body().id != null) {
                    addExercisesToPlan(response.body().id, new ArrayList<>(selectedExercises), 0);
                } else {
                    setLoading(loading, false);
                    toast("Could not create plan.");
                }
            }

            @Override
            public void onFailure(Call<WorkoutPlan> call, Throwable t) {
                setLoading(loading, false);
                toast("Network error: " + t.getMessage());
            }
        });
    }

    private void addExercisesToPlan(long planId, List<Exercise> selectedExercises, int index) {
        if (index >= selectedExercises.size()) {
            setLoading(loading, false);
            toast("Workout plan created.");
            finish();
            return;
        }

        WorkoutExercise request = new WorkoutExercise();
        request.exerciseId = selectedExercises.get(index).id;
        request.sets = parseIntOrDefault(setsInput.getText().toString(), 3);
        request.reps = parseIntOrDefault(repsInput.getText().toString(), 10);
        request.weight = parseDoubleOrDefault(weightInput.getText().toString(), 0.0);
        request.restTimeSeconds = parseIntOrDefault(restInput.getText().toString(), 90);

        api.addWorkoutExercise(planId, request).enqueue(new Callback<WorkoutExercise>() {
            @Override
            public void onResponse(Call<WorkoutExercise> call, Response<WorkoutExercise> response) {
                if (response.isSuccessful()) {
                    addExercisesToPlan(planId, selectedExercises, index + 1);
                } else {
                    setLoading(loading, false);
                    toast("Plan created, but an exercise could not be added.");
                }
            }

            @Override
            public void onFailure(Call<WorkoutExercise> call, Throwable t) {
                setLoading(loading, false);
                toast("Network error: " + t.getMessage());
            }
        });
    }

    private int parseIntOrDefault(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private double parseDoubleOrDefault(String value, double fallback) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception ignored) {
            return fallback;
        }
    }
}
