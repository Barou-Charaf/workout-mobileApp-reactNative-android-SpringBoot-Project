package com.example.gymtracker.repository;

import com.example.gymtracker.entity.WorkoutSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {
    List<WorkoutSession> findByUserId(Long userId);
    Optional<WorkoutSession> findByIdAndUserId(Long id, Long userId);
}
