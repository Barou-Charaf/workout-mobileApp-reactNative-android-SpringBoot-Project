package com.example.gymtracker.service;

import com.example.gymtracker.dto.ExerciseDtos.ExerciseRequest;
import com.example.gymtracker.dto.ExerciseDtos.ExerciseResponse;
import com.example.gymtracker.entity.Exercise;
import com.example.gymtracker.entity.User;
import com.example.gymtracker.exception.ResourceNotFoundException;
import com.example.gymtracker.mapper.ExerciseMapper;
import com.example.gymtracker.repository.ExerciseRepository;
import com.example.gymtracker.repository.ProgressRepository;
import com.example.gymtracker.repository.WorkoutExerciseRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExerciseService {
    private final ExerciseRepository exerciseRepository;
    private final ProgressRepository progressRepository;
    private final WorkoutExerciseRepository workoutExerciseRepository;
    private final ExerciseMapper exerciseMapper;
    private final CurrentUserService currentUserService;

    public List<ExerciseResponse> findAll() {
        User user = currentUserService.getCurrentUser();
        return exerciseRepository.findByUserId(user.getId()).stream().map(exerciseMapper::toDto).toList();
    }

    public ExerciseResponse findById(Long id) {
        return exerciseMapper.toDto(getOwnedEntity(id));
    }

    public ExerciseResponse create(ExerciseRequest request) {
        Exercise exercise = exerciseMapper.toEntity(request);
        exercise.setUser(currentUserService.getCurrentUser());
        return exerciseMapper.toDto(exerciseRepository.save(exercise));
    }

    public ExerciseResponse update(Long id, ExerciseRequest request) {
        Exercise exercise = getOwnedEntity(id);
        exerciseMapper.updateEntity(exercise, request);
        return exerciseMapper.toDto(exerciseRepository.save(exercise));
    }

    @Transactional
    public void delete(Long id) {
        Exercise exercise = getOwnedEntity(id);
        Long userId = exercise.getUser().getId();
        workoutExerciseRepository.deleteByExerciseIdAndWorkoutPlan_User_Id(exercise.getId(), userId);
        progressRepository.deleteByExerciseIdAndUserId(exercise.getId(), userId);
        exerciseRepository.delete(exercise);
    }

    public Exercise getEntity(Long id) {
        return getOwnedEntity(id);
    }

    public Exercise getOwnedEntity(Long id) {
        User user = currentUserService.getCurrentUser();
        return exerciseRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Exercise not found"));
    }
}
