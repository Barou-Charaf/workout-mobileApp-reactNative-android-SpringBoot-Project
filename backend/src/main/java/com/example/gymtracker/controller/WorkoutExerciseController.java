package com.example.gymtracker.controller;

import com.example.gymtracker.dto.WorkoutDtos.WorkoutExerciseRequest;
import com.example.gymtracker.dto.WorkoutDtos.WorkoutExerciseResponse;
import com.example.gymtracker.service.WorkoutExerciseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workout-exercises")
@RequiredArgsConstructor
public class WorkoutExerciseController {
    private final WorkoutExerciseService workoutExerciseService;

    @PutMapping("/{id}")
    public ResponseEntity<WorkoutExerciseResponse> update(@PathVariable Long id, @Valid @RequestBody WorkoutExerciseRequest request) {
        return ResponseEntity.ok(workoutExerciseService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        workoutExerciseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
