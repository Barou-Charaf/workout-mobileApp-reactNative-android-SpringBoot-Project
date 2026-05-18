package com.example.gymtracker.controller;

import com.example.gymtracker.dto.AiDtos.AiPlanRequest;
import com.example.gymtracker.dto.WorkoutDtos.WorkoutPlanResponse;
import com.example.gymtracker.service.AiWorkoutPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiWorkoutPlanController {
    private final AiWorkoutPlanService aiWorkoutPlanService;

    @PostMapping("/workout-plan")
    public ResponseEntity<WorkoutPlanResponse> generateWorkoutPlan(@Valid @RequestBody AiPlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(aiWorkoutPlanService.generatePlan(request));
    }
}
