package com.example.gymtracker.service;

import com.example.gymtracker.dto.WorkoutDtos.ProgressRequest;
import com.example.gymtracker.dto.WorkoutDtos.ProgressResponse;
import com.example.gymtracker.entity.Exercise;
import com.example.gymtracker.entity.Progress;
import com.example.gymtracker.entity.User;
import com.example.gymtracker.mapper.WorkoutMapper;
import com.example.gymtracker.repository.ProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProgressService {
    private final ProgressRepository progressRepository;
    private final CurrentUserService currentUserService;
    private final ExerciseService exerciseService;
    private final WorkoutMapper workoutMapper;

    public List<ProgressResponse> findAllForCurrentUser() {
        User user = currentUserService.getCurrentUser();
        return progressRepository.findByUserId(user.getId()).stream().map(workoutMapper::toDto).toList();
    }

    public ProgressResponse create(ProgressRequest request) {
        User user = currentUserService.getCurrentUser();
        Exercise exercise = exerciseService.getOwnedEntity(request.exerciseId());
        Progress progress = Progress.builder()
                .user(user)
                .exercise(exercise)
                .date(request.date())
                .weight(request.weight())
                .reps(request.reps())
                .sets(request.sets())
                .build();
        return workoutMapper.toDto(progressRepository.save(progress));
    }

    public List<ProgressResponse> findByExercise(Long exerciseId) {
        User user = currentUserService.getCurrentUser();
        return progressRepository.findByUserIdAndExerciseId(user.getId(), exerciseId).stream()
                .map(workoutMapper::toDto)
                .toList();
    }
}
