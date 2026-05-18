package com.example.gymtracker.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class WorkoutDtos {
    public record WorkoutPlanRequest(
            @NotBlank String title,
            String description
    ) {}

    public record WorkoutPlanResponse(
            Long id,
            String title,
            String description,
            LocalDateTime createdAt,
            Long userId,
            List<WorkoutExerciseResponse> exercises
    ) {}

    public record WorkoutExerciseRequest(
            @NotNull Long exerciseId,
            @Min(1) Integer sets,
            @Min(1) Integer reps,
            @DecimalMin("0.0") Double weight,
            @Min(0) Integer restTimeSeconds
    ) {}

    public record WorkoutExerciseResponse(
            Long id,
            Long exerciseId,
            String exerciseName,
            String muscleGroup,
            Integer sets,
            Integer reps,
            Double weight,
            Integer restTimeSeconds
    ) {}

    public record WorkoutSessionRequest(
            @NotNull Long workoutPlanId,
            @NotNull LocalDate sessionDate,
            @Min(1) Integer durationMinutes,
            String notes,
            @NotNull Boolean completed
    ) {}

    public record WorkoutSessionResponse(
            Long id,
            Long workoutPlanId,
            String workoutPlanTitle,
            LocalDate sessionDate,
            Integer durationMinutes,
            String notes,
            Boolean completed
    ) {}

    public record ProgressRequest(
            @NotNull Long exerciseId,
            @NotNull LocalDate date,
            @DecimalMin("0.0") Double weight,
            @Min(1) Integer reps,
            @Min(1) Integer sets
    ) {}

    public record ProgressResponse(
            Long id,
            Long exerciseId,
            String exerciseName,
            LocalDate date,
            Double weight,
            Integer reps,
            Integer sets
    ) {}
}
