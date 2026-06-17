package com.regpub.clientcapture.service.impl;

import com.regpub.clientcapture.entity.PasswordResetToken;
import com.regpub.clientcapture.repository.PasswordResetTokenRepository;
import com.regpub.clientcapture.service.PasswordResetService;
import com.regpub.clientcapture.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserService userService;
    private final Optional<JavaMailSender> mailSender;
    private static String lastResetLink = null;

    @Value("${app.password-reset.expiry-minutes:30}")
    private long tokenExpiryMinutes;

    @Value("${spring.mail.username:no-reply@regpub.local}")
    private String fromEmail;

    public PasswordResetServiceImpl(PasswordResetTokenRepository tokenRepository,
                                    UserService userService,
                                    Optional<JavaMailSender> mailSender) {
        this.tokenRepository = tokenRepository;
        this.userService = userService;
        this.mailSender = mailSender;
    }

    @Override
    public void sendResetLinkIfUserExists(String email, String appBaseUrl) {
        if (email == null || email.trim().isEmpty()) {
            return;
        }

        String normalizedEmail = email.trim().toLowerCase();
        if (userService.findByEmail(normalizedEmail).isEmpty()) {
            return;
        }

        tokenRepository.findByEmailIgnoreCaseAndUsedFalse(normalizedEmail)
                .forEach(existing -> {
                    existing.setUsed(true);
                    tokenRepository.save(existing);
                });

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setEmail(normalizedEmail);
        resetToken.setToken(generateToken());
        resetToken.setCreatedAt(LocalDateTime.now());
        resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(tokenExpiryMinutes));
        resetToken.setUsed(false);
        tokenRepository.save(resetToken);

        String encodedEmail = URLEncoder.encode(normalizedEmail, StandardCharsets.UTF_8);
        String encodedToken = URLEncoder.encode(resetToken.getToken(), StandardCharsets.UTF_8);
        String resetLink = appBaseUrl + "/reset-password?email=" + encodedEmail + "&token=" + encodedToken;
        sendResetMail(normalizedEmail, resetLink);
    }

    @Override
    public boolean isValidToken(String email, String token) {
        Optional<PasswordResetToken> tokenEntity = findToken(email, token);
        return tokenEntity.isPresent() && !isExpiredOrUsed(tokenEntity.get());
    }

    @Override
    public void resetPassword(String email, String token, String newPassword) {
        PasswordResetToken resetToken = findToken(email, token)
                .orElseThrow(() -> new RuntimeException("Invalid reset verification details."));

        if (isExpiredOrUsed(resetToken)) {
            throw new RuntimeException("The reset link has expired or was already used.");
        }

        userService.updatePasswordByEmail(email, newPassword);
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
    }

    private Optional<PasswordResetToken> findToken(String email, String token) {
        if (email == null || token == null) {
            return Optional.empty();
        }
        return tokenRepository.findByEmailIgnoreCaseAndToken(email.trim(), token.trim());
    }

    private boolean isExpiredOrUsed(PasswordResetToken token) {
        return token.isUsed() || token.getExpiresAt().isBefore(LocalDateTime.now());
    }

    private String generateToken() {
        byte[] bytes = new byte[24];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private void sendResetMail(String email, String resetLink) {
        System.out.println("=== PASSWORD RESET LINK ===");
        System.out.println("Email: " + email);
        System.out.println("Reset Link: " + resetLink);
        System.out.println("===========================");
        lastResetLink = resetLink;

        if (mailSender.isEmpty()) {
            System.out.println("Mail sender is not configured. Reset link for " + email + ": " + resetLink);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(email);
        message.setSubject("Reset your password");
        message.setText("We received a password reset request for your account.\n\n"
                + "Use the link below to verify your email and set a new password:\n"
                + resetLink + "\n\n"
                + "This link expires in " + tokenExpiryMinutes + " minutes.");

        try {
            mailSender.get().send(message);
        } catch (Exception ex) {
            // Keep user-facing behavior unchanged if email setup is unavailable.
            System.out.println("Password reset email could not be sent: " + ex.getMessage());
            System.out.println("Reset link for " + email + ": " + resetLink);
        }
    }
}


