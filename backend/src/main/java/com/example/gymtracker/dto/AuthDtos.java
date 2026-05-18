package com.example.gymtracker.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class AuthDtos {
    public record RegisterRequest(
            @NotBlank String fullName,
            @Email @NotBlank String email,
            @Size(min = 6) String password
    ) {}

    public record RegisterCodeRequest(
            @NotBlank String fullName,
            @Email @NotBlank String email,
            @Size(min = 6) String password
    ) {}

    public record VerifyRegisterRequest(
            @NotBlank String fullName,
            @Email @NotBlank String email,
            @Size(min = 6) String password,
            @NotBlank String code
    ) {}

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password
    ) {}

    public record GoogleAuthRequest(
            @NotBlank String idToken,
            String email,
            String fullName
    ) {}

    public record MessageResponse(String message) {}

    public record AuthResponse(
            String token,
            String tokenType,
            UserDto user
    ) {}

    public record UserDto(
            Long id,
            String fullName,
            String email,
            String role,
            LocalDateTime createdAt
    ) {}
}
