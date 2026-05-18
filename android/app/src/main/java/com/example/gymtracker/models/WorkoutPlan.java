package com.example.gymtracker.models;

import java.util.List;

public class WorkoutPlan {
    public Long id;
    public String title;
    public String description;
    public String createdAt;
    public Long userId;
    public List<WorkoutExercise> exercises;

    public WorkoutPlan() {}

    public WorkoutPlan(String title, String description) {
        this.title = title;
        this.description = description;
    }
}
