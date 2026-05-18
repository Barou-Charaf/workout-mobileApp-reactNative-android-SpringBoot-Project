package com.example.gymtracker.service;

import com.example.gymtracker.dto.AuthDtos.AuthResponse;
import com.example.gymtracker.dto.AuthDtos.GoogleAuthRequest;
import com.example.gymtracker.dto.AuthDtos.LoginRequest;
import com.example.gymtracker.dto.AuthDtos.RegisterCodeRequest;
import com.example.gymtracker.dto.AuthDtos.RegisterRequest;
import com.example.gymtracker.dto.AuthDtos.VerifyRegisterRequest;
import com.example.gymtracker.entity.Role;
import com.example.gymtracker.entity.User;
import com.example.gymtracker.exception.BadRequestException;
import com.example.gymtracker.exception.DuplicateResourceException;
import com.example.gymtracker.mapper.UserMapper;
import com.example.gymtracker.repository.UserRepository;
import com.example.gymtracker.security.JwtService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final EmailVerificationService emailVerificationService;

    @Value("${app.google.client-id}")
    private String googleClientId;

    public void requestRegisterCode(RegisterCodeRequest request) {
        if (userRepository.existsByEmail(request.email().toLowerCase())) {
            throw new DuplicateResourceException("Email is already registered");
        }
        emailVerificationService.sendRegisterCode(request.email(), request.fullName());
    }

    @Transactional
    public AuthResponse verifyAndRegister(VerifyRegisterRequest request) {
        if (!emailVerificationService.verifyCode(request.email(), request.code())) {
            throw new BadRequestException("Invalid or expired verification code");
        }
        return createUser(request.fullName(), request.email(), request.password());
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        return createUser(request.fullName(), request.email(), request.password());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password()));
        User user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new DuplicateResourceException("Invalid credentials"));
        return new AuthResponse(jwtService.generateToken(user), "Bearer", userMapper.toDto(user));
    }

    @Transactional
    public AuthResponse googleLogin(GoogleAuthRequest request) {
        GoogleIdToken.Payload payload = verifyGoogleToken(request.idToken());
        String email = payload.getEmail().toLowerCase();
        String fullName = (String) payload.get("name");

        User user = userRepository.findByEmail(email).orElseGet(() -> userRepository.save(User.builder()
                .fullName(fullName == null || fullName.isBlank() ? "Google User" : fullName)
                .email(email)
                .password(passwordEncoder.encode("GOOGLE_AUTH_USER"))
                .role(Role.USER)
                .build()));
        return new AuthResponse(jwtService.generateToken(user), "Bearer", userMapper.toDto(user));
    }

    private GoogleIdToken.Payload verifyGoogleToken(String idToken) {
        if (googleClientId == null || googleClientId.isBlank() || googleClientId.startsWith("replace-with")) {
            throw new BadRequestException("Configure app.google.client-id before using Google sign-in");
        }
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();
            GoogleIdToken verifiedToken = verifier.verify(idToken);
            if (verifiedToken == null) {
                throw new BadRequestException("Invalid Google token");
            }
            return verifiedToken.getPayload();
        } catch (BadRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BadRequestException("Could not verify Google token");
        }
    }

    private AuthResponse createUser(String fullName, String email, String password) {
        String normalizedEmail = email.toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Email is already registered");
        }

        User user = User.builder()
                .fullName(fullName)
                .email(normalizedEmail)
                .password(passwordEncoder.encode(password))
                .role(Role.USER)
                .build();
        User saved = userRepository.save(user);
        return new AuthResponse(jwtService.generateToken(saved), "Bearer", userMapper.toDto(saved));
    }
}
