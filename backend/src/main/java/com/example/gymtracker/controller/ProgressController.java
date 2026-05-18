package com.example.gymtracker.controller;

import com.example.gymtracker.dto.WorkoutDtos.ProgressRequest;
import com.example.gymtracker.dto.WorkoutDtos.ProgressResponse;
import com.example.gymtracker.service.ProgressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
public class ProgressController {
    private final ProgressService progressService;

    @GetMapping
    public ResponseEntity<List<ProgressResponse>> findAll() {
        return ResponseEntity.ok(progressService.findAllForCurrentUser());
    }

    @PostMapping
    public ResponseEntity<ProgressResponse> create(@Valid @RequestBody ProgressRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(progressService.create(request));
    }

    @GetMapping("/exercise/{exerciseId}")
    public ResponseEntity<List<ProgressResponse>> findByExercise(@PathVariable Long exerciseId) {
        return ResponseEntity.ok(progressService.findByExercise(exerciseId));
    }
}
