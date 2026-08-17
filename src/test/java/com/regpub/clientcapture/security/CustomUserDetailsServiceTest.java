package com.regpub.clientcapture.security;

import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService service;

    private User user;

    @BeforeEach
    void setup() {
        user = new User();
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword123");
    }

    @Test
    @DisplayName("Admin user → enabled=true, authority=ROLE_ADMIN")
    void adminUser_enabled() {
        user.setRole("ADMIN");
        user.setProcessorAccessEnabled(true);
        when(userRepository.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("test@example.com");

        assertTrue(details.isEnabled());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    @DisplayName("Processor with access enabled → enabled=true")
    void processor_accessEnabled() {
        user.setRole("PROCESSOR");
        user.setProcessorAccessEnabled(true);
        when(userRepository.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("test@example.com");

        assertTrue(details.isEnabled());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PROCESSOR")));
    }

    @Test
    @DisplayName("Processor with access disabled → enabled=false")
    void processor_accessDisabled() {
        user.setRole("PROCESSOR");
        user.setProcessorAccessEnabled(false);
        when(userRepository.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("test@example.com");

        assertFalse(details.isEnabled());
    }

    @Test
    @DisplayName("Processor with null processorAccessEnabled → enabled=false")
    void processor_nullAccess() {
        user.setRole("PROCESSOR");
        user.setProcessorAccessEnabled(null);
        when(userRepository.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("test@example.com");

        assertFalse(details.isEnabled());
    }

    @Test
    @DisplayName("Null role → defaults to PROCESSOR")
    void nullRole_defaultsToProcessor() {
        user.setRole(null);
        user.setProcessorAccessEnabled(true);
        when(userRepository.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("test@example.com");

        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PROCESSOR")));
    }

    @Test
    @DisplayName("User not found → throws UsernameNotFoundException")
    void userNotFound_throws() {
        when(userRepository.findByEmailIgnoreCase("unknown@test.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> service.loadUserByUsername("unknown@test.com"));
    }
}
