package com.regpub.clientcapture.service.impl;

import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.repository.ResearchEntryRepository;
import com.regpub.clientcapture.repository.TaskRepository;
import com.regpub.clientcapture.repository.UserRepository;
import jakarta.transaction.Transactional;
import com.regpub.clientcapture.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class UserServiceImpl implements UserService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserRepository repo;
    private final TaskRepository taskRepository;
    private final ResearchEntryRepository researchEntryRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository repo,
                           TaskRepository taskRepository,
                           ResearchEntryRepository researchEntryRepository,
                           PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.taskRepository = taskRepository;
        this.researchEntryRepository = researchEntryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User save(User u) {
        if (u == null) {
            throw new RuntimeException("User payload cannot be null");
        }

        String email = u.getEmail() == null ? null : u.getEmail().trim().toLowerCase();
        if (email == null || email.isEmpty()) {
            throw new RuntimeException("Email is required");
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new RuntimeException("Please enter a valid email address");
        }

        if (repo.existsByEmailIgnoreCase(email)) {
            throw new RuntimeException("Email already exists: " + email);
        }

        u.setEmail(email);

        validatePassword(u.getPassword());
        u.setPassword(passwordEncoder.encode(u.getPassword()));

        if (u.getRole() == null || u.getRole().trim().isEmpty()) {
            u.setRole("PROCESSOR");
        } else {
            u.setRole(u.getRole().trim().toUpperCase());
        }

        if ("PROCESSOR".equals(u.getRole())) {
            // New processors require admin approval before they can access processor dashboards.
            if (u.getProcessorAccessEnabled() == null) {
                u.setProcessorAccessEnabled(false);
            }
        } else {
            u.setProcessorAccessEnabled(true);
        }

        return repo.save(u);
    }

    @Override
    public List<User> all() {
        return repo.findAll();
    }
    @Override
    @Transactional
    public void deleteById(Long id) {
        findById(id);

        // Clear dependent references first to prevent FK violations during user delete.
        taskRepository.clearAssignmentsByUserId(id);
        researchEntryRepository.clearCreatedByForUser(id);

        repo.deleteById(id);
    }

    @Override
    public User findById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public User update(User user) {
        if (user.getRole() != null) {
            user.setRole(user.getRole().trim().toUpperCase());
            if ("PROCESSOR".equals(user.getRole())) {
                if (user.getProcessorAccessEnabled() == null) {
                    user.setProcessorAccessEnabled(false);
                }
            } else {
                user.setProcessorAccessEnabled(true);
            }
        }
        return repo.save(user);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return Optional.empty();
        }
        return repo.findByEmailIgnoreCase(email.trim());
    }

    @Override
    public void updatePasswordByEmail(String email, String rawPassword) {
        User user = findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new RuntimeException("Password is required");
        }

        validatePassword(rawPassword);

        user.setPassword(passwordEncoder.encode(rawPassword));
        repo.save(user);
    }

    @Override
    public void setProcessorAccess(Long userId, boolean allowed) {
        User user = findById(userId);
        if (!"PROCESSOR".equalsIgnoreCase(user.getRole())) {
            throw new RuntimeException("Access control can be changed only for PROCESSOR users.");
        }
        user.setProcessorAccessEnabled(allowed);
        repo.save(user);
    }

    private void validatePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new RuntimeException("Password is required");
        }

        String pwd = rawPassword.trim();
        if (pwd.length() < 8) {
            throw new RuntimeException("Password must be at least 8 characters long");
        }
        if (!pwd.matches(".*[A-Z].*")) {
            throw new RuntimeException("Password must include at least one uppercase letter");
        }
        if (!pwd.matches(".*[a-z].*")) {
            throw new RuntimeException("Password must include at least one lowercase letter");
        }
        if (!pwd.matches(".*\\d.*")) {
            throw new RuntimeException("Password must include at least one number");
        }
    }

}
