package com.regpub.clientcapture.service.impl;

import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.repository.ResearchEntryRepository;
import com.regpub.clientcapture.repository.TaskRepository;
import com.regpub.clientcapture.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock private UserRepository repo;
    @Mock private TaskRepository taskRepository;
    @Mock private ResearchEntryRepository researchEntryRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl service;

    // ===== save() tests =====

    @Nested
    @DisplayName("save()")
    class SaveTests {

        @Test
        @DisplayName("Null user → throws")
        void nullUser() {
            RuntimeException ex = assertThrows(RuntimeException.class, () -> service.save(null));
            assertTrue(ex.getMessage().contains("null"));
        }

        @Test
        @DisplayName("Null email → throws")
        void nullEmail() {
            User u = new User();
            u.setEmail(null);
            u.setPassword("Abcdef1!");
            RuntimeException ex = assertThrows(RuntimeException.class, () -> service.save(u));
            assertTrue(ex.getMessage().contains("Email"));
        }

        @Test
        @DisplayName("Empty email → throws")
        void emptyEmail() {
            User u = new User();
            u.setEmail("  ");
            u.setPassword("Abcdef1!");
            RuntimeException ex = assertThrows(RuntimeException.class, () -> service.save(u));
            assertTrue(ex.getMessage().contains("Email"));
        }

        @Test
        @DisplayName("Invalid email format → throws")
        void invalidEmailFormat() {
            User u = new User();
            u.setEmail("not-an-email");
            u.setPassword("Abcdef1!");
            RuntimeException ex = assertThrows(RuntimeException.class, () -> service.save(u));
            assertTrue(ex.getMessage().contains("valid email"));
        }

        @Test
        @DisplayName("Duplicate email → throws")
        void duplicateEmail() {
            User u = new User();
            u.setEmail("dup@test.com");
            u.setPassword("Abcdef1!");
            when(repo.existsByEmailIgnoreCase("dup@test.com")).thenReturn(true);

            RuntimeException ex = assertThrows(RuntimeException.class, () -> service.save(u));
            assertTrue(ex.getMessage().contains("already exists"));
        }

        @Test
        @DisplayName("Valid save → encodes password, sets role")
        void validSave() {
            User u = new User();
            u.setEmail("valid@test.com");
            u.setPassword("ValidPass1");
            u.setRole(null);

            when(repo.existsByEmailIgnoreCase("valid@test.com")).thenReturn(false);
            when(passwordEncoder.encode("ValidPass1")).thenReturn("encoded");
            when(repo.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

            User result = service.save(u);

            assertEquals("valid@test.com", result.getEmail());
            assertEquals("encoded", result.getPassword());
            assertEquals("PROCESSOR", result.getRole());
            assertFalse(result.getProcessorAccessEnabled());
        }

        @Test
        @DisplayName("Non-processor role → processorAccessEnabled=true")
        void adminRole_accessEnabled() {
            User u = new User();
            u.setEmail("admin@test.com");
            u.setPassword("AdminPass1");
            u.setRole("ADMIN");

            when(repo.existsByEmailIgnoreCase("admin@test.com")).thenReturn(false);
            when(passwordEncoder.encode("AdminPass1")).thenReturn("encoded");
            when(repo.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

            User result = service.save(u);

            assertEquals("ADMIN", result.getRole());
            assertTrue(result.getProcessorAccessEnabled());
        }
    }

    // ===== Password validation =====

    @Nested
    @DisplayName("Password validation")
    class PasswordValidationTests {

        @Test
        @DisplayName("Too short → throws")
        void tooShort() {
            User u = new User();
            u.setEmail("a@b.com");
            u.setPassword("Short1");
            when(repo.existsByEmailIgnoreCase("a@b.com")).thenReturn(false);

            RuntimeException ex = assertThrows(RuntimeException.class, () -> service.save(u));
            assertTrue(ex.getMessage().contains("8 characters"));
        }

        @Test
        @DisplayName("No uppercase → throws")
        void noUppercase() {
            User u = new User();
            u.setEmail("a@b.com");
            u.setPassword("alllower1");
            when(repo.existsByEmailIgnoreCase("a@b.com")).thenReturn(false);

            RuntimeException ex = assertThrows(RuntimeException.class, () -> service.save(u));
            assertTrue(ex.getMessage().contains("uppercase"));
        }

        @Test
        @DisplayName("No lowercase → throws")
        void noLowercase() {
            User u = new User();
            u.setEmail("a@b.com");
            u.setPassword("ALLUPPER1");
            when(repo.existsByEmailIgnoreCase("a@b.com")).thenReturn(false);

            RuntimeException ex = assertThrows(RuntimeException.class, () -> service.save(u));
            assertTrue(ex.getMessage().contains("lowercase"));
        }

        @Test
        @DisplayName("No digit → throws")
        void noDigit() {
            User u = new User();
            u.setEmail("a@b.com");
            u.setPassword("NoDigitHere");
            when(repo.existsByEmailIgnoreCase("a@b.com")).thenReturn(false);

            RuntimeException ex = assertThrows(RuntimeException.class, () -> service.save(u));
            assertTrue(ex.getMessage().contains("number"));
        }
    }

    // ===== all() =====

    @Test
    @DisplayName("all() returns list from repository")
    void all_returnsList() {
        User u = new User();
        u.setEmail("x@y.com");
        when(repo.findAll()).thenReturn(List.of(u));

        List<User> result = service.all();
        assertEquals(1, result.size());
    }

    // ===== findById() =====

    @Test
    @DisplayName("findById() found → returns user")
    void findById_found() {
        User u = new User();
        u.setEmail("x@y.com");
        when(repo.findById(1L)).thenReturn(Optional.of(u));

        User result = service.findById(1L);
        assertEquals("x@y.com", result.getEmail());
    }

    @Test
    @DisplayName("findById() not found → throws")
    void findById_notFound() {
        when(repo.findById(999L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.findById(999L));
    }

    // ===== deleteById() =====

    @Test
    @DisplayName("deleteById() clears references and deletes")
    void deleteById_success() {
        User u = new User();
        u.setEmail("del@test.com");
        when(repo.findById(1L)).thenReturn(Optional.of(u));

        service.deleteById(1L);

        verify(taskRepository).clearAssignmentsByUserId(1L);
        verify(researchEntryRepository).clearCreatedByForUser(1L);
        verify(repo).deleteById(1L);
    }

    // ===== update() =====

    @Test
    @DisplayName("update() normalizes role to uppercase")
    void update_normalizesRole() {
        User u = new User();
        u.setRole("admin");
        when(repo.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User result = service.update(u);
        assertEquals("ADMIN", result.getRole());
        assertTrue(result.getProcessorAccessEnabled());
    }

    @Test
    @DisplayName("update() processor role sets access to false if null")
    void update_processorRole() {
        User u = new User();
        u.setRole("processor");
        u.setProcessorAccessEnabled(null);
        when(repo.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User result = service.update(u);
        assertEquals("PROCESSOR", result.getRole());
        assertFalse(result.getProcessorAccessEnabled());
    }

    // ===== findByEmail() =====

    @Test
    @DisplayName("findByEmail() null → empty optional")
    void findByEmail_null() {
        Optional<User> result = service.findByEmail(null);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("findByEmail() empty string → empty optional")
    void findByEmail_empty() {
        Optional<User> result = service.findByEmail("  ");
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("findByEmail() found → returns user")
    void findByEmail_found() {
        User u = new User();
        u.setEmail("found@test.com");
        when(repo.findByEmailIgnoreCase("found@test.com")).thenReturn(Optional.of(u));

        Optional<User> result = service.findByEmail("found@test.com");
        assertTrue(result.isPresent());
    }

    // ===== updatePasswordByEmail() =====

    @Test
    @DisplayName("updatePasswordByEmail() user not found → throws")
    void updatePassword_userNotFound() {
        when(repo.findByEmailIgnoreCase("no@test.com")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.updatePasswordByEmail("no@test.com", "NewPass1"));
    }

    @Test
    @DisplayName("updatePasswordByEmail() valid → encodes and saves")
    void updatePassword_valid() {
        User u = new User();
        u.setEmail("user@test.com");
        when(repo.findByEmailIgnoreCase("user@test.com")).thenReturn(Optional.of(u));
        when(passwordEncoder.encode("NewValid1")).thenReturn("encodedNew");
        when(repo.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        service.updatePasswordByEmail("user@test.com", "NewValid1");

        verify(passwordEncoder).encode("NewValid1");
        verify(repo).save(u);
    }

    // ===== setProcessorAccess() =====

    @Test
    @DisplayName("setProcessorAccess() non-processor → throws")
    void setProcessorAccess_nonProcessor() {
        User u = new User();
        u.setRole("ADMIN");
        when(repo.findById(1L)).thenReturn(Optional.of(u));

        assertThrows(RuntimeException.class, () -> service.setProcessorAccess(1L, true));
    }

    @Test
    @DisplayName("setProcessorAccess() valid → toggles access")
    void setProcessorAccess_valid() {
        User u = new User();
        u.setRole("PROCESSOR");
        u.setProcessorAccessEnabled(false);
        when(repo.findById(1L)).thenReturn(Optional.of(u));
        when(repo.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        service.setProcessorAccess(1L, true);

        assertTrue(u.getProcessorAccessEnabled());
        verify(repo).save(u);
    }
}
