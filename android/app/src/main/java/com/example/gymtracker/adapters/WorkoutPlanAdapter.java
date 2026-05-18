package com.example.gymtracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gymtracker.R;
import com.example.gymtracker.models.WorkoutPlan;

import java.util.ArrayList;
import java.util.List;

public class WorkoutPlanAdapter extends RecyclerView.Adapter<WorkoutPlanAdapter.PlanViewHolder> {
    public interface OnPlanClickListener {
        void onPlanClick(WorkoutPlan plan);
    }

    private final List<WorkoutPlan> plans = new ArrayList<>();
    private final OnPlanClickListener listener;

    public WorkoutPlanAdapter(OnPlanClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<WorkoutPlan> items) {
        plans.clear();
        if (items != null) {
            plans.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PlanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_workout_plan, parent, false);
        return new PlanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlanViewHolder holder, int position) {
        WorkoutPlan plan = plans.get(position);
        holder.title.setText(plan.title);
        holder.description.setText(plan.description == null ? "" : plan.description);
        holder.itemView.setOnClickListener(v -> listener.onPlanClick(plan));
    }

    @Override
    public int getItemCount() {
        return plans.size();
    }

    static class PlanViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView description;

        PlanViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.planTitle);
            description = itemView.findViewById(R.id.planDescription);
        }
    }
}
