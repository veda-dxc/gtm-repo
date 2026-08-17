package com.regpub.clientcapture.service.impl;

import com.regpub.clientcapture.entity.PasswordResetToken;
import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.repository.PasswordResetTokenRepository;
import com.regpub.clientcapture.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceImplTest {

    @Mock
    private PasswordResetTokenRepository tokenRepository;

    @Mock
    private UserService userService;

    @Mock
    private JavaMailSender mailSender;

    private PasswordResetServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new PasswordResetServiceImpl(tokenRepository, userService, Optional.of(mailSender));
        ReflectionTestUtils.setField(service, "tokenExpiryMinutes", 30L);
        ReflectionTestUtils.setField(service, "fromEmail", "no-reply@test.com");
    }

    @Nested
    class SendResetLinkTests {

        @Test
        @DisplayName("null email → does nothing")
        void nullEmail() {
            service.sendResetLinkIfUserExists(null, "http://localhost");
            verifyNoInteractions(tokenRepository);
        }

        @Test
        @DisplayName("empty email → does nothing")
        void emptyEmail() {
            service.sendResetLinkIfUserExists("  ", "http://localhost");
            verifyNoInteractions(tokenRepository);
        }

        @Test
        @DisplayName("user not found → does nothing")
        void userNotFound() {
            when(userService.findByEmail("unknown@test.com")).thenReturn(Optional.empty());
            service.sendResetLinkIfUserExists("unknown@test.com", "http://localhost");
            verify(tokenRepository, never()).save(any());
        }

        @Test
        @DisplayName("user found → invalidates old tokens, creates new, sends email")
        void userFound_sendsEmail() {
            User user = new User();
            user.setEmail("user@test.com");
            user.setProcessorAccessEnabled(false);

            when(userService.findByEmail("user@test.com")).thenReturn(Optional.of(user));
            when(tokenRepository.findByEmailIgnoreCaseAndUsedFalse("user@test.com"))
                    .thenReturn(Collections.emptyList());
            when(tokenRepository.save(any(PasswordResetToken.class))).thenAnswer(i -> i.getArgument(0));

            service.sendResetLinkIfUserExists("user@test.com", "http://localhost:8080");

            verify(tokenRepository).save(any(PasswordResetToken.class));
            verify(mailSender).send(any(SimpleMailMessage.class));
        }
    }

    @Nested
    class IsValidTokenTests {

        @Test
        @DisplayName("null email → false")
        void nullEmail() {
            assertThat(service.isValidToken(null, "tok")).isFalse();
        }

        @Test
        @DisplayName("null token → false")
        void nullToken() {
            assertThat(service.isValidToken("email@t.com", null)).isFalse();
        }

        @Test
        @DisplayName("token not found → false")
        void tokenNotFound() {
            when(tokenRepository.findByEmailIgnoreCaseAndToken("a@b.com", "tok")).thenReturn(Optional.empty());
            assertThat(service.isValidToken("a@b.com", "tok")).isFalse();
        }

        @Test
        @DisplayName("expired token → false")
        void expiredToken() {
            PasswordResetToken token = new PasswordResetToken();
            token.setExpiresAt(LocalDateTime.now().minusMinutes(1));
            token.setUsed(false);
            when(tokenRepository.findByEmailIgnoreCaseAndToken("a@b.com", "tok")).thenReturn(Optional.of(token));

            assertThat(service.isValidToken("a@b.com", "tok")).isFalse();
        }

        @Test
        @DisplayName("used token → false")
        void usedToken() {
            PasswordResetToken token = new PasswordResetToken();
            token.setExpiresAt(LocalDateTime.now().plusMinutes(10));
            token.setUsed(true);
            when(tokenRepository.findByEmailIgnoreCaseAndToken("a@b.com", "tok")).thenReturn(Optional.of(token));

            assertThat(service.isValidToken("a@b.com", "tok")).isFalse();
        }

        @Test
        @DisplayName("valid token → true")
        void validToken() {
            PasswordResetToken token = new PasswordResetToken();
            token.setExpiresAt(LocalDateTime.now().plusMinutes(10));
            token.setUsed(false);
            when(tokenRepository.findByEmailIgnoreCaseAndToken("a@b.com", "tok")).thenReturn(Optional.of(token));

            assertThat(service.isValidToken("a@b.com", "tok")).isTrue();
        }
    }

    @Nested
    class ResetPasswordTests {

        @Test
        @DisplayName("token not found → throws")
        void tokenNotFound() {
            when(tokenRepository.findByEmailIgnoreCaseAndToken("a@b.com", "tok")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.resetPassword("a@b.com", "tok", "NewPass1"))
                    .isInstanceOf(RuntimeException.class);
        }

        @Test
        @DisplayName("expired token → throws")
        void expiredToken() {
            PasswordResetToken token = new PasswordResetToken();
            token.setExpiresAt(LocalDateTime.now().minusMinutes(5));
            token.setUsed(false);
            when(tokenRepository.findByEmailIgnoreCaseAndToken("a@b.com", "tok")).thenReturn(Optional.of(token));

            assertThatThrownBy(() -> service.resetPassword("a@b.com", "tok", "NewPass1"))
                    .isInstanceOf(RuntimeException.class);
        }

        @Test
        @DisplayName("valid token → updates password and marks used")
        void validToken_resetsPassword() {
            PasswordResetToken token = new PasswordResetToken();
            token.setExpiresAt(LocalDateTime.now().plusMinutes(10));
            token.setUsed(false);
            when(tokenRepository.findByEmailIgnoreCaseAndToken("a@b.com", "tok")).thenReturn(Optional.of(token));

            service.resetPassword("a@b.com", "tok", "NewPass1");

            verify(userService).updatePasswordByEmail("a@b.com", "NewPass1");
            assertThat(token.isUsed()).isTrue();
            verify(tokenRepository).save(token);
        }
    }
}
