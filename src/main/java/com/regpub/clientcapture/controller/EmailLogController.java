package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.entity.EmailLog;
import com.regpub.clientcapture.repository.EmailLogRepository;
import com.regpub.clientcapture.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/email")
public class EmailLogController {

    private final EmailLogRepository repo;
    private final UserRepository userRepository;

    public EmailLogController(EmailLogRepository repo, UserRepository userRepository) {
        this.repo = repo;
        this.userRepository = userRepository;
    }

    @PostMapping("/log")
    public ResponseEntity<?> logEmail(@RequestBody EmailLog payload, Authentication authentication) {
        if (authentication != null) {
            userRepository.findByEmailIgnoreCase(authentication.getName()).ifPresent(payload::setFromUser);
        }
        if (payload.getSentAt() == null) payload.setSentAt(LocalDateTime.now());
        EmailLog saved = repo.save(payload);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/logs")
    public List<EmailLog> listByProcessor(@RequestParam Long processorId) {
        return repo.findByFromUser_IdOrderBySentAtDesc(processorId);
    }
}

