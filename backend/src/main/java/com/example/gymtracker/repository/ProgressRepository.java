package com.example.gymtracker.repository;

import com.example.gymtracker.entity.Progress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProgressRepository extends JpaRepository<Progress, Long> {
    List<Progress> findByUserId(Long userId);
    List<Progress> findByUserIdAndExerciseId(Long userId, Long exerciseId);

    @Modifying
    @Query("delete from Progress p where p.exercise.id = :exerciseId and p.user.id = :userId")
    void deleteByExerciseIdAndUserId(@Param("exerciseId") Long exerciseId, @Param("userId") Long userId);
}
