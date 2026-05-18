package com.example.gymtracker.service;

import com.example.gymtracker.dto.WorkoutDtos.WorkoutSessionRequest;
import com.example.gymtracker.dto.WorkoutDtos.WorkoutSessionResponse;
import com.example.gymtracker.entity.User;
import com.example.gymtracker.entity.WorkoutPlan;
import com.example.gymtracker.entity.WorkoutSession;
import com.example.gymtracker.exception.ResourceNotFoundException;
import com.example.gymtracker.mapper.WorkoutMapper;
import com.example.gymtracker.repository.WorkoutSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkoutSessionService {
    private final WorkoutSessionRepository workoutSessionRepository;
    private final CurrentUserService currentUserService;
    private final WorkoutPlanService workoutPlanService;
    private final WorkoutMapper workoutMapper;

    public List<WorkoutSessionResponse> findAllForCurrentUser() {
        User user = currentUserService.getCurrentUser();
        return workoutSessionRepository.findByUserId(user.getId()).stream().map(workoutMapper::toDto).toList();
    }

    public WorkoutSessionResponse create(WorkoutSessionRequest request) {
        User user = currentUserService.getCurrentUser();
        WorkoutPlan plan = workoutPlanService.getOwnedPlan(request.workoutPlanId());
        WorkoutSession session = WorkoutSession.builder()
                .user(user)
                .workoutPlan(plan)
                .sessionDate(request.sessionDate())
                .durationMinutes(request.durationMinutes())
                .notes(request.notes())
                .completed(request.completed())
                .build();
        return workoutMapper.toDto(workoutSessionRepository.save(session));
    }

    public WorkoutSessionResponse update(Long id, WorkoutSessionRequest request) {
        WorkoutSession session = getOwnedSession(id);
        WorkoutPlan plan = workoutPlanService.getOwnedPlan(request.workoutPlanId());
        session.setWorkoutPlan(plan);
        session.setSessionDate(request.sessionDate());
        session.setDurationMinutes(request.durationMinutes());
        session.setNotes(request.notes());
        session.setCompleted(request.completed());
        return workoutMapper.toDto(workoutSessionRepository.save(session));
    }

    public void delete(Long id) {
        workoutSessionRepository.delete(getOwnedSession(id));
    }

    private WorkoutSession getOwnedSession(Long id) {
        User user = currentUserService.getCurrentUser();
        return workoutSessionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Workout session not found"));
    }
}
