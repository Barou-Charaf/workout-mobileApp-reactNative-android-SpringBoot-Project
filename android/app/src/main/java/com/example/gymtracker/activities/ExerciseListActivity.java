package com.example.gymtracker.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gymtracker.R;
import com.example.gymtracker.adapters.ExerciseAdapter;
import com.example.gymtracker.models.Exercise;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExerciseListActivity extends BaseActivity {
    private ExerciseAdapter adapter;
    private ProgressBar loading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercise_list);
        initBase();

        loading = findViewById(R.id.loading);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        adapter = new ExerciseAdapter(exercise -> {
            Intent intent = new Intent(this, ExerciseDetailsActivity.class);
            intent.putExtra("exercise_id", exercise.id);
            startActivity(intent);
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.addExerciseButton).setOnClickListener(v -> startActivity(new Intent(this, EditExerciseActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExercises();
    }

    private void loadExercises() {
        setLoading(loading, true);
        api.getExercises().enqueue(new Callback<List<Exercise>>() {
            @Override
            public void onResponse(Call<List<Exercise>> call, Response<List<Exercise>> response) {
                setLoading(loading, false);
                if (response.isSuccessful()) {
                    adapter.submitList(response.body());
                } else {
                    toast("Could not load exercises.");
                }
            }

            @Override
            public void onFailure(Call<List<Exercise>> call, Throwable t) {
                setLoading(loading, false);
                toast("Network error: " + t.getMessage());
            }
        });
    }
}
