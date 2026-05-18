package com.example.gymtracker.controller;

import com.example.gymtracker.dto.AuthDtos.AuthResponse;
import com.example.gymtracker.dto.AuthDtos.GoogleAuthRequest;
import com.example.gymtracker.dto.AuthDtos.LoginRequest;
import com.example.gymtracker.dto.AuthDtos.MessageResponse;
import com.example.gymtracker.dto.AuthDtos.RegisterCodeRequest;
import com.example.gymtracker.dto.AuthDtos.RegisterRequest;
import com.example.gymtracker.dto.AuthDtos.VerifyRegisterRequest;
import com.example.gymtracker.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/register/request-code")
    public ResponseEntity<MessageResponse> requestRegisterCode(@Valid @RequestBody RegisterCodeRequest request) {
        authService.requestRegisterCode(request);
        return ResponseEntity.ok(new MessageResponse("Verification code sent"));
    }

    @PostMapping("/register/verify")
    public ResponseEntity<AuthResponse> verifyAndRegister(@Valid @RequestBody VerifyRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.verifyAndRegister(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleLogin(@Valid @RequestBody GoogleAuthRequest request) {
        return ResponseEntity.ok(authService.googleLogin(request));
    }
}
