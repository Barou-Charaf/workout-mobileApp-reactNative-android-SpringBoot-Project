package com.example.gymtracker.dto;

import jakarta.validation.constraints.NotBlank;

public class ExerciseDtos {
    public record ExerciseRequest(
            @NotBlank String name,
            @NotBlank String muscleGroup,
            String description,
            @NotBlank String difficultyLevel
    ) {}

    public record ExerciseResponse(
            Long id,
            String name,
            String muscleGroup,
            String description,
            String difficultyLevel
    ) {}
}
