package com.example.gymtracker.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gymtracker.R;
import com.example.gymtracker.adapters.WorkoutPlanAdapter;
import com.example.gymtracker.models.WorkoutPlan;
import com.google.android.material.button.MaterialButton;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WorkoutPlansActivity extends BaseActivity {
    private WorkoutPlanAdapter adapter;
    private ProgressBar loading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout_plans);
        initBase();

        loading = findViewById(R.id.loading);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        adapter = new WorkoutPlanAdapter(plan -> {
            Intent intent = new Intent(this, WorkoutPlanDetailsActivity.class);
            intent.putExtra("plan_id", plan.id);
            startActivity(intent);
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        MaterialButton createButton = findViewById(R.id.createPlanButton);
        createButton.setOnClickListener(v -> goTo(CreateWorkoutPlanActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (api != null) {
            loadPlans();
        }
    }

    private void loadPlans() {
        setLoading(loading, true);
        api.getWorkoutPlans().enqueue(new Callback<List<WorkoutPlan>>() {
            @Override
            public void onResponse(Call<List<WorkoutPlan>> call, Response<List<WorkoutPlan>> response) {
                setLoading(loading, false);
                if (response.isSuccessful()) {
                    adapter.submitList(response.body());
                } else {
                    toast("Could not load plans.");
                }
            }

            @Override
            public void onFailure(Call<List<WorkoutPlan>> call, Throwable t) {
                setLoading(loading, false);
                toast("Network error: " + t.getMessage());
            }
        });
    }
}
