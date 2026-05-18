package com.example.gymtracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gymtracker.R;
import com.example.gymtracker.models.ProgressEntry;

import java.util.ArrayList;
import java.util.List;

public class ProgressAdapter extends RecyclerView.Adapter<ProgressAdapter.ProgressViewHolder> {
    private final List<ProgressEntry> entries = new ArrayList<>();

    public void submitList(List<ProgressEntry> items) {
        entries.clear();
        if (items != null) {
            entries.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProgressViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_progress, parent, false);
        return new ProgressViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProgressViewHolder holder, int position) {
        ProgressEntry entry = entries.get(position);
        holder.title.setText(entry.exerciseName == null ? "Exercise " + entry.exerciseId : entry.exerciseName);
        holder.meta.setText(entry.date + "  |  " + entry.sets + "x" + entry.reps + " @ " + entry.weight + " kg");
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static class ProgressViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView meta;

        ProgressViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.progressTitle);
            meta = itemView.findViewById(R.id.progressMeta);
        }
    }
}
