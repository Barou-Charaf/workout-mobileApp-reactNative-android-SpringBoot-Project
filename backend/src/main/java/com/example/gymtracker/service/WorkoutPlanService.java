package com.example.gymtracker.service;

import com.example.gymtracker.dto.WorkoutDtos.WorkoutPlanRequest;
import com.example.gymtracker.dto.WorkoutDtos.WorkoutPlanResponse;
import com.example.gymtracker.entity.User;
import com.example.gymtracker.entity.WorkoutPlan;
import com.example.gymtracker.exception.ResourceNotFoundException;
import com.example.gymtracker.mapper.WorkoutMapper;
import com.example.gymtracker.repository.WorkoutPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkoutPlanService {
    private final WorkoutPlanRepository workoutPlanRepository;
    private final CurrentUserService currentUserService;
    private final WorkoutMapper workoutMapper;

    public List<WorkoutPlanResponse> findAllForCurrentUser() {
        User user = currentUserService.getCurrentUser();
        return workoutPlanRepository.findByUserId(user.getId()).stream().map(workoutMapper::toDto).toList();
    }

    public WorkoutPlanResponse findById(Long id) {
        return workoutMapper.toDto(getOwnedPlan(id));
    }

    public WorkoutPlanResponse create(WorkoutPlanRequest request) {
        User user = currentUserService.getCurrentUser();
        WorkoutPlan plan = WorkoutPlan.builder()
                .title(request.title())
                .description(request.description())
                .user(user)
                .build();
        return workoutMapper.toDto(workoutPlanRepository.save(plan));
    }

    public WorkoutPlanResponse update(Long id, WorkoutPlanRequest request) {
        WorkoutPlan plan = getOwnedPlan(id);
        plan.setTitle(request.title());
        plan.setDescription(request.description());
        return workoutMapper.toDto(workoutPlanRepository.save(plan));
    }

    public void delete(Long id) {
        workoutPlanRepository.delete(getOwnedPlan(id));
    }

    public WorkoutPlan getOwnedPlan(Long id) {
        User user = currentUserService.getCurrentUser();
        return workoutPlanRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Workout plan not found"));
    }
}
