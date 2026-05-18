package com.example.gymtracker.mapper;

import com.example.gymtracker.dto.ExerciseDtos.ExerciseRequest;
import com.example.gymtracker.dto.ExerciseDtos.ExerciseResponse;
import com.example.gymtracker.entity.Exercise;
import org.springframework.stereotype.Component;

@Component
public class ExerciseMapper {
    public Exercise toEntity(ExerciseRequest request) {
        return Exercise.builder()
                .name(request.name())
                .muscleGroup(request.muscleGroup())
                .description(request.description())
                .difficultyLevel(request.difficultyLevel())
                .build();
    }

    public void updateEntity(Exercise exercise, ExerciseRequest request) {
        exercise.setName(request.name());
        exercise.setMuscleGroup(request.muscleGroup());
        exercise.setDescription(request.description());
        exercise.setDifficultyLevel(request.difficultyLevel());
    }

    public ExerciseResponse toDto(Exercise exercise) {
        return new ExerciseResponse(
                exercise.getId(),
                exercise.getName(),
                exercise.getMuscleGroup(),
                exercise.getDescription(),
                exercise.getDifficultyLevel()
        );
    }
}
