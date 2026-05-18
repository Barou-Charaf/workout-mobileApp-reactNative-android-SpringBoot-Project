package com.example.gymtracker.mapper;

import com.example.gymtracker.dto.WorkoutDtos.ProgressResponse;
import com.example.gymtracker.dto.WorkoutDtos.WorkoutExerciseResponse;
import com.example.gymtracker.dto.WorkoutDtos.WorkoutPlanResponse;
import com.example.gymtracker.dto.WorkoutDtos.WorkoutSessionResponse;
import com.example.gymtracker.entity.Progress;
import com.example.gymtracker.entity.WorkoutExercise;
import com.example.gymtracker.entity.WorkoutPlan;
import com.example.gymtracker.entity.WorkoutSession;
import org.springframework.stereotype.Component;

@Component
public class WorkoutMapper {
    public WorkoutExerciseResponse toDto(WorkoutExercise item) {
        return new WorkoutExerciseResponse(
                item.getId(),
                item.getExercise().getId(),
                item.getExercise().getName(),
                item.getExercise().getMuscleGroup(),
                item.getSets(),
                item.getReps(),
                item.getWeight(),
                item.getRestTimeSeconds()
        );
    }

    public WorkoutPlanResponse toDto(WorkoutPlan plan) {
        return new WorkoutPlanResponse(
                plan.getId(),
                plan.getTitle(),
                plan.getDescription(),
                plan.getCreatedAt(),
                plan.getUser().getId(),
                plan.getWorkoutExercises().stream().map(this::toDto).toList()
        );
    }

    public WorkoutSessionResponse toDto(WorkoutSession session) {
        return new WorkoutSessionResponse(
                session.getId(),
                session.getWorkoutPlan().getId(),
                session.getWorkoutPlan().getTitle(),
                session.getSessionDate(),
                session.getDurationMinutes(),
                session.getNotes(),
                session.getCompleted()
        );
    }

    public ProgressResponse toDto(Progress progress) {
        return new ProgressResponse(
                progress.getId(),
                progress.getExercise().getId(),
                progress.getExercise().getName(),
                progress.getDate(),
                progress.getWeight(),
                progress.getReps(),
                progress.getSets()
        );
    }
}
