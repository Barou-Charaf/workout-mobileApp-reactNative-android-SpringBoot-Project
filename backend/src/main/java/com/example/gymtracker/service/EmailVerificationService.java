package com.example.gymtracker.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailVerificationService {
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final Map<String, VerificationCode> codes = new ConcurrentHashMap<>();

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Value("${app.email.dev-fallback-enabled:true}")
    private boolean devFallbackEnabled;

    public void sendRegisterCode(String email, String fullName) {
        String normalizedEmail = email.toLowerCase();
        String code = String.valueOf(100000 + RANDOM.nextInt(900000));
        codes.put(normalizedEmail, new VerificationCode(code, LocalDateTime.now().plusMinutes(10)));

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender != null && isMailConfigured()) {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailUsername);
            message.setTo(normalizedEmail);
            message.setSubject("Gym Tracker verification code");
            message.setText("Hi " + fullName + ",\n\nYour Gym Tracker verification code is: " + code + "\n\nThis code expires in 10 minutes.");
            try {
                mailSender.send(message);
                log.info("Verification code email sent to {}", normalizedEmail);
                return;
            } catch (MailException ex) {
                log.error("Could not send verification email to {}. Check SMTP host, username, and app password.", normalizedEmail, ex);
                if (!devFallbackEnabled) {
                    throw ex;
                }
                log.warn("DEV FALLBACK ENABLED. Verification code for {} is {}", normalizedEmail, code);
                return;
            }
        }

        if (devFallbackEnabled) {
            log.warn("Email is not fully configured. DEV FALLBACK verification code for {} is {}", normalizedEmail, code);
            return;
        }

        throw new IllegalStateException("Email service is not configured");
    }

    public boolean verifyCode(String email, String code) {
        String normalizedEmail = email.toLowerCase();
        VerificationCode stored = codes.get(normalizedEmail);
        if (stored == null || stored.expiresAt().isBefore(LocalDateTime.now())) {
            codes.remove(normalizedEmail);
            return false;
        }
        boolean valid = stored.code().equals(code);
        if (valid) {
            codes.remove(normalizedEmail);
        }
        return valid;
    }

    private boolean isMailConfigured() {
        return mailHost != null && !mailHost.isBlank()
                && mailUsername != null && !mailUsername.isBlank()
                && mailPassword != null && !mailPassword.isBlank();
    }

    private record VerificationCode(String code, LocalDateTime expiresAt) {}
}
