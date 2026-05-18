package com.example.gymtracker.dto;

import jakarta.validation.constraints.NotBlank;

public class AiDtos {
    public record AiPlanRequest(@NotBlank String prompt) {}
}
