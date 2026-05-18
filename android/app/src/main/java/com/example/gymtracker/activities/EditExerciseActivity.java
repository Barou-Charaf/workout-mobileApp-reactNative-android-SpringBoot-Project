package com.example.gymtracker.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import com.example.gymtracker.R;
import com.example.gymtracker.models.Exercise;
import com.google.android.material.button.MaterialButton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditExerciseActivity extends BaseActivity {
    private EditText nameInput;
    private EditText descriptionInput;
    private Spinner muscleGroupSpinner;
    private Spinner difficultySpinner;
    private ProgressBar loading;
    private long exerciseId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_exercise);
        initBase();

        exerciseId = getIntent().getLongExtra("exercise_id", -1);
        nameInput = findViewById(R.id.nameInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        muscleGroupSpinner = findViewById(R.id.muscleGroupSpinner);
        difficultySpinner = findViewById(R.id.difficultySpinner);
        loading = findViewById(R.id.loading);

        ArrayAdapter<CharSequence> muscleAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.muscle_groups,
                R.layout.item_spinner
        );
        muscleAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        muscleGroupSpinner.setAdapter(muscleAdapter);

        ArrayAdapter<CharSequence> difficultyAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.difficulty_levels,
                R.layout.item_spinner
        );
        difficultyAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        difficultySpinner.setAdapter(difficultyAdapter);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        MaterialButton saveButton = findViewById(R.id.saveExerciseButton);
        saveButton.setOnClickListener(v -> saveExercise());

        if (exerciseId > 0) {
            ((TextView) findViewById(R.id.screenTitle)).setText("Edit Exercise");
            loadExercise();
        }
    }

    private void loadExercise() {
        setLoading(loading, true);
        api.getExercise(exerciseId).enqueue(new Callback<Exercise>() {
            @Override
            public void onResponse(Call<Exercise> call, Response<Exercise> response) {
                setLoading(loading, false);
                if (response.isSuccessful() && response.body() != null) {
                    Exercise exercise = response.body();
                    nameInput.setText(exercise.name);
                    descriptionInput.setText(exercise.description);
                    selectSpinnerValue(muscleGroupSpinner, exercise.muscleGroup);
                    selectDifficulty(exercise.difficultyLevel);
                } else {
                    toast("Exercise not found.");
                }
            }

            @Override
            public void onFailure(Call<Exercise> call, Throwable t) {
                setLoading(loading, false);
                toast("Network error: " + t.getMessage());
            }
        });
    }

    private void selectDifficulty(String difficulty) {
        selectSpinnerValue(difficultySpinner, difficulty);
    }

    private void selectSpinnerValue(Spinner spinner, String value) {
        if (value == null) {
            return;
        }
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void saveExercise() {
        String name = nameInput.getText().toString().trim();
        if (name.isEmpty()) {
            toast("Enter exercise name.");
            return;
        }

        Exercise exercise = new Exercise(
                name,
                muscleGroupSpinner.getSelectedItem().toString(),
                descriptionInput.getText().toString().trim(),
                difficultySpinner.getSelectedItem().toString()
        );

        setLoading(loading, true);
        Call<Exercise> call = exerciseId > 0 ? api.updateExercise(exerciseId, exercise) : api.createExercise(exercise);
        call.enqueue(new Callback<Exercise>() {
            @Override
            public void onResponse(Call<Exercise> call, Response<Exercise> response) {
                setLoading(loading, false);
                if (response.isSuccessful()) {
                    toast(exerciseId > 0 ? "Exercise updated." : "Exercise added.");
                    finish();
                } else {
                    toast("Could not save exercise.");
                }
            }

            @Override
            public void onFailure(Call<Exercise> call, Throwable t) {
                setLoading(loading, false);
                toast("Network error: " + t.getMessage());
            }
        });
    }
}
