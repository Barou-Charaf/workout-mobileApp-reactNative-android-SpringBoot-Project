package com.example.gymtracker.models;

public class AuthModels {
    public static class RegisterRequest {
        public String fullName;
        public String email;
        public String password;

        public RegisterRequest(String fullName, String email, String password) {
            this.fullName = fullName;
            this.email = email;
            this.password = password;
        }
    }

    public static class VerifyRegisterRequest {
        public String fullName;
        public String email;
        public String password;
        public String code;

        public VerifyRegisterRequest(String fullName, String email, String password, String code) {
            this.fullName = fullName;
            this.email = email;
            this.password = password;
            this.code = code;
        }
    }

    public static class LoginRequest {
        public String email;
        public String password;

        public LoginRequest(String email, String password) {
            this.email = email;
            this.password = password;
        }
    }

    public static class AuthResponse {
        public String token;
        public String tokenType;
        public UserModel user;
    }

    public static class GoogleAuthRequest {
        public String idToken;
        public String email;
        public String fullName;

        public GoogleAuthRequest(String idToken, String email, String fullName) {
            this.idToken = idToken;
            this.email = email;
            this.fullName = fullName;
        }
    }

    public static class MessageResponse {
        public String message;
    }
}
