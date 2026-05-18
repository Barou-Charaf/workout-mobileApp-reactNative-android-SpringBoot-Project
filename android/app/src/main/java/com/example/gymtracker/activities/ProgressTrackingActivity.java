package com.example.gymtracker.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gymtracker.R;
import com.example.gymtracker.adapters.ProgressAdapter;
import com.example.gymtracker.models.Exercise;
import com.example.gymtracker.models.ProgressEntry;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProgressTrackingActivity extends BaseActivity {
    private ProgressAdapter adapter;
    private Spinner exerciseSpinner;
    private EditText weightInput;
    private EditText repsInput;
    private EditText setsInput;
    private ProgressBar loading;
    private final List<Exercise> exercises = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress_tracking);
        initBase();

        exerciseSpinner = findViewById(R.id.exerciseSpinner);
        weightInput = findViewById(R.id.weightInput);
        repsInput = findViewById(R.id.repsInput);
        setsInput = findViewById(R.id.setsInput);
        loading = findViewById(R.id.loading);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        adapter = new ProgressAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        MaterialButton saveButton = findViewById(R.id.saveProgressButton);
        saveButton.setOnClickListener(v -> saveProgress());
        loadExercises();
        loadProgress();
    }

    private void loadExercises() {
        api.getExercises().enqueue(new Callback<List<Exercise>>() {
            @Override
            public void onResponse(Call<List<Exercise>> call, Response<List<Exercise>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    exercises.clear();
                    exercises.addAll(response.body());
                    List<String> names = new ArrayList<>();
                    if (exercises.isEmpty()) {
                        names.add("No exercises yet");
                    } else {
                        for (Exercise exercise : exercises) {
                            names.add(exercise.name + "  |  " + exercise.muscleGroup);
                        }
                    }
                    ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(ProgressTrackingActivity.this, R.layout.item_spinner, names);
                    spinnerAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
                    exerciseSpinner.setAdapter(spinnerAdapter);
                }
            }

            @Override
            public void onFailure(Call<List<Exercise>> call, Throwable t) {
                toast("Network error: " + t.getMessage());
            }
        });
    }

    private void loadProgress() {
        setLoading(loading, true);
        api.getProgress().enqueue(new Callback<List<ProgressEntry>>() {
            @Override
            public void onResponse(Call<List<ProgressEntry>> call, Response<List<ProgressEntry>> response) {
                setLoading(loading, false);
                if (response.isSuccessful()) {
                    adapter.submitList(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<ProgressEntry>> call, Throwable t) {
                setLoading(loading, false);
                toast("Network error: " + t.getMessage());
            }
        });
    }

    private void saveProgress() {
        String weight = weightInput.getText().toString().trim();
        String reps = repsInput.getText().toString().trim();
        String sets = setsInput.getText().toString().trim();
        if (exercises.isEmpty()) {
            toast("Add an exercise first.");
            return;
        }
        if (weight.isEmpty() || reps.isEmpty() || sets.isEmpty()) {
            toast("Fill weight, reps, and sets.");
            return;
        }

        ProgressEntry request = new ProgressEntry();
        request.exerciseId = exercises.get(exerciseSpinner.getSelectedItemPosition()).id;
        request.date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        request.weight = Double.parseDouble(weight);
        request.reps = Integer.parseInt(reps);
        request.sets = Integer.parseInt(sets);
        setLoading(loading, true);
        api.createProgress(request).enqueue(new Callback<ProgressEntry>() {
            @Override
            public void onResponse(Call<ProgressEntry> call, Response<ProgressEntry> response) {
                setLoading(loading, false);
                if (response.isSuccessful()) {
                    toast("Progress logged.");
                    loadProgress();
                } else {
                    toast("Could not log progress.");
                }
            }

            @Override
            public void onFailure(Call<ProgressEntry> call, Throwable t) {
                setLoading(loading, false);
                toast("Network error: " + t.getMessage());
            }
        });
    }
}
