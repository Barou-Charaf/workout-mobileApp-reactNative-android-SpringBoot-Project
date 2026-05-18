package com.example.gymtracker.models;

public class Exercise {
    public Long id;
    public String name;
    public String muscleGroup;
    public String description;
    public String difficultyLevel;

    public Exercise() {}

    public Exercise(String name, String muscleGroup, String description, String difficultyLevel) {
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.description = description;
        this.difficultyLevel = difficultyLevel;
    }
}
