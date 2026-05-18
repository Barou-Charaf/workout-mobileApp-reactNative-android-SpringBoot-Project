package com.example.gymtracker.repository;

import com.example.gymtracker.entity.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    List<Exercise> findByUserId(Long userId);
    Optional<Exercise> findByIdAndUserId(Long id, Long userId);
    Optional<Exercise> findByUserIdAndNameIgnoreCase(Long userId, String name);
}
