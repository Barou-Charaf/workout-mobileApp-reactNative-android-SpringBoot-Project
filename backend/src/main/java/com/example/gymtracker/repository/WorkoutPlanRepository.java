package com.example.gymtracker.repository;

import com.example.gymtracker.entity.WorkoutPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkoutPlanRepository extends JpaRepository<WorkoutPlan, Long> {
    List<WorkoutPlan> findByUserId(Long userId);
    Optional<WorkoutPlan> findByIdAndUserId(Long id, Long userId);
}
