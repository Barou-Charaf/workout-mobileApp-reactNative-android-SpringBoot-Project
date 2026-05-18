package com.example.gymtracker.repository;

import com.example.gymtracker.entity.WorkoutExercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface WorkoutExerciseRepository extends JpaRepository<WorkoutExercise, Long> {
    Optional<WorkoutExercise> findByIdAndWorkoutPlan_User_Id(Long id, Long userId);

    @Modifying
    @Query("delete from WorkoutExercise we where we.exercise.id = :exerciseId and we.workoutPlan.user.id = :userId")
    void deleteByExerciseIdAndWorkoutPlan_User_Id(@Param("exerciseId") Long exerciseId, @Param("userId") Long userId);
}
