package com.example.gymtracker.service;

import com.example.gymtracker.dto.AiDtos.AiPlanRequest;
import com.example.gymtracker.dto.WorkoutDtos.WorkoutPlanResponse;
import com.example.gymtracker.entity.Exercise;
import com.example.gymtracker.entity.User;
import com.example.gymtracker.entity.WorkoutExercise;
import com.example.gymtracker.entity.WorkoutPlan;
import com.example.gymtracker.exception.BadRequestException;
import com.example.gymtracker.mapper.WorkoutMapper;
import com.example.gymtracker.repository.ExerciseRepository;
import com.example.gymtracker.repository.WorkoutPlanRepository;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiWorkoutPlanService {
    private final CurrentUserService currentUserService;
    private final ExerciseRepository exerciseRepository;
    private final WorkoutPlanRepository workoutPlanRepository;
    private final WorkoutMapper workoutMapper;
    private final ObjectMapper objectMapper;

    @Value("${app.mistral.api-key:}")
    private String mistralApiKey;

    @Value("${app.mistral.model:mistral-small-latest}")
    private String mistralModel;

    @Value("${app.mistral.api-url:https://api.mistral.ai/v1/chat/completions}")
    private String mistralApiUrl;

    @Transactional
    public WorkoutPlanResponse generatePlan(AiPlanRequest request) {
        if (mistralApiKey == null || mistralApiKey.isBlank()) {
            throw new BadRequestException("Mistral API key is not configured");
        }

        User user = currentUserService.getCurrentUser();
        GeneratedPlan generatedPlan = requestPlanFromMistral(request.prompt());
        if (generatedPlan.exercises() == null || generatedPlan.exercises().isEmpty()) {
            throw new BadRequestException("AI did not return exercises for the plan");
        }

        WorkoutPlan plan = WorkoutPlan.builder()
                .title(clean(generatedPlan.title(), "AI Workout Plan"))
                .description(clean(generatedPlan.description(), request.prompt()))
                .user(user)
                .build();

        for (GeneratedExercise generatedExercise : generatedPlan.exercises()) {
            Exercise exercise = exerciseRepository.findByUserIdAndNameIgnoreCase(user.getId(), clean(generatedExercise.name(), "Exercise"))
                    .orElseGet(() -> exerciseRepository.save(Exercise.builder()
                            .name(clean(generatedExercise.name(), "Exercise"))
                            .muscleGroup(clean(generatedExercise.muscleGroup(), "Full Body"))
                            .description(clean(generatedExercise.description(), "AI generated exercise"))
                            .difficultyLevel(clean(generatedExercise.difficultyLevel(), "Beginner"))
                            .user(user)
                            .build()));

            plan.getWorkoutExercises().add(WorkoutExercise.builder()
                    .workoutPlan(plan)
                    .exercise(exercise)
                    .sets(valueOrDefault(generatedExercise.sets(), 3))
                    .reps(valueOrDefault(generatedExercise.reps(), 10))
                    .weight(generatedExercise.weight() == null ? 0.0 : generatedExercise.weight())
                    .restTimeSeconds(valueOrDefault(generatedExercise.restTimeSeconds(), 90))
                    .build());
        }

        return workoutMapper.toDto(workoutPlanRepository.save(plan));
    }

    private GeneratedPlan requestPlanFromMistral(String userPrompt) {
        try {
            Map<String, Object> payload = Map.of(
                    "model", mistralModel,
                    "temperature", 0.3,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt()),
                            Map.of("role", "user", "content", userPrompt)
                    )
            );

            String body = objectMapper.writeValueAsString(payload);
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(mistralApiUrl))
                    .timeout(Duration.ofSeconds(45))
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + mistralApiKey)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient().send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new BadRequestException("Mistral API error: " + response.statusCode() + ". Check the API key, model, and request prompt.");
            }

            JsonNode root = objectMapper.readTree(response.body());
            JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.isEmpty()) {
                throw new BadRequestException("Mistral did not return a workout plan");
            }
            String content = choices.get(0).path("message").path("content").asText();
            return objectMapper.readValue(extractJson(content), GeneratedPlan.class);
        } catch (BadRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BadRequestException("Could not generate workout plan with Mistral");
        }
    }

    private String systemPrompt() {
        return """
                You are an expert gym coach inside a workout tracker app.
                Create a practical workout plan from the user's request.
                Return only valid JSON with this exact structure:
                {
                  "title": "string",
                  "description": "string",
                  "exercises": [
                    {
                      "name": "string",
                      "muscleGroup": "Chest|Back|Shoulders|Biceps|Triceps|Forearms|Core|Abs|Glutes|Quadriceps|Hamstrings|Calves|Legs|Full Body|Cardio|Mobility",
                      "description": "string",
                      "difficultyLevel": "Beginner|Intermediate|Advanced",
                      "sets": 3,
                      "reps": 10,
                      "weight": 0.0,
                      "restTimeSeconds": 90
                    }
                  ]
                }
                Keep the number of exercises requested by the user when specified.
                Use weight 0.0 for bodyweight or unspecified loading.
                """;
    }

    private String extractJson(String content) {
        String trimmed = content.trim();
        if (trimmed.startsWith("```")) {
            int firstBrace = trimmed.indexOf('{');
            int lastBrace = trimmed.lastIndexOf('}');
            if (firstBrace >= 0 && lastBrace > firstBrace) {
                return trimmed.substring(firstBrace, lastBrace + 1);
            }
        }
        return trimmed;
    }

    private String clean(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private int valueOrDefault(Integer value, int fallback) {
        return value == null || value < 0 ? fallback : value;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GeneratedPlan(String title, String description, List<GeneratedExercise> exercises) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GeneratedExercise(
            String name,
            String muscleGroup,
            String description,
            String difficultyLevel,
            Integer sets,
            Integer reps,
            Double weight,
            Integer restTimeSeconds
    ) {}
}
