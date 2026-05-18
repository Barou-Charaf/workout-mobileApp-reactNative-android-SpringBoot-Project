package com.example.gymtracker.service;

import com.example.gymtracker.dto.WorkoutDtos.WorkoutExerciseRequest;
import com.example.gymtracker.dto.WorkoutDtos.WorkoutExerciseResponse;
import com.example.gymtracker.entity.Exercise;
import com.example.gymtracker.entity.User;
import com.example.gymtracker.entity.WorkoutExercise;
import com.example.gymtracker.entity.WorkoutPlan;
import com.example.gymtracker.exception.ResourceNotFoundException;
import com.example.gymtracker.mapper.WorkoutMapper;
import com.example.gymtracker.repository.WorkoutExerciseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WorkoutExerciseService {
    private final WorkoutExerciseRepository workoutExerciseRepository;
    private final WorkoutPlanService workoutPlanService;
    private final ExerciseService exerciseService;
    private final CurrentUserService currentUserService;
    private final WorkoutMapper workoutMapper;

    public WorkoutExerciseResponse addToPlan(Long planId, WorkoutExerciseRequest request) {
        WorkoutPlan plan = workoutPlanService.getOwnedPlan(planId);
        Exercise exercise = exerciseService.getOwnedEntity(request.exerciseId());
        WorkoutExercise item = WorkoutExercise.builder()
                .workoutPlan(plan)
                .exercise(exercise)
                .sets(request.sets())
                .reps(request.reps())
                .weight(request.weight())
                .restTimeSeconds(request.restTimeSeconds())
                .build();
        return workoutMapper.toDto(workoutExerciseRepository.save(item));
    }

    public WorkoutExerciseResponse update(Long id, WorkoutExerciseRequest request) {
        WorkoutExercise item = getOwnedWorkoutExercise(id);
        Exercise exercise = exerciseService.getOwnedEntity(request.exerciseId());
        item.setExercise(exercise);
        item.setSets(request.sets());
        item.setReps(request.reps());
        item.setWeight(request.weight());
        item.setRestTimeSeconds(request.restTimeSeconds());
        return workoutMapper.toDto(workoutExerciseRepository.save(item));
    }

    public void delete(Long id) {
        workoutExerciseRepository.delete(getOwnedWorkoutExercise(id));
    }

    private WorkoutExercise getOwnedWorkoutExercise(Long id) {
        User user = currentUserService.getCurrentUser();
        return workoutExerciseRepository.findByIdAndWorkoutPlan_User_Id(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Workout exercise not found"));
    }
}
