package com.example.gymtracker.controller;

import com.example.gymtracker.dto.WorkoutDtos.WorkoutExerciseRequest;
import com.example.gymtracker.dto.WorkoutDtos.WorkoutExerciseResponse;
import com.example.gymtracker.dto.WorkoutDtos.WorkoutPlanRequest;
import com.example.gymtracker.dto.WorkoutDtos.WorkoutPlanResponse;
import com.example.gymtracker.service.WorkoutExerciseService;
import com.example.gymtracker.service.WorkoutPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/workout-plans")
@RequiredArgsConstructor
public class WorkoutPlanController {
    private final WorkoutPlanService workoutPlanService;
    private final WorkoutExerciseService workoutExerciseService;

    @GetMapping
    public ResponseEntity<List<WorkoutPlanResponse>> findAll() {
        return ResponseEntity.ok(workoutPlanService.findAllForCurrentUser());
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkoutPlanResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(workoutPlanService.findById(id));
    }

    @PostMapping
    public ResponseEntity<WorkoutPlanResponse> create(@Valid @RequestBody WorkoutPlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutPlanService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkoutPlanResponse> update(@PathVariable Long id, @Valid @RequestBody WorkoutPlanRequest request) {
        return ResponseEntity.ok(workoutPlanService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        workoutPlanService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{planId}/exercises")
    public ResponseEntity<WorkoutExerciseResponse> addExercise(
            @PathVariable Long planId,
            @Valid @RequestBody WorkoutExerciseRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutExerciseService.addToPlan(planId, request));
    }
}
