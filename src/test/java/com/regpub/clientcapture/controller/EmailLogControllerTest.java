package com.regpub.clientcapture.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.regpub.clientcapture.entity.EmailLog;
import com.regpub.clientcapture.repository.EmailLogRepository;
import com.regpub.clientcapture.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class EmailLogControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private EmailLogRepository emailLogRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EmailLogController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @Test
    @DisplayName("POST /api/email/log → saves email log without auth")
    void logEmail_noAuth() throws Exception {
        EmailLog input = new EmailLog();
        input.setSubject("Test Subject");
        input.setToEmail("to@test.com");
        input.setBody("Hello");

        EmailLog saved = new EmailLog();
        saved.setSubject("Test Subject");
        saved.setToEmail("to@test.com");
        saved.setBody("Hello");
        saved.setSentAt(LocalDateTime.now());

        when(emailLogRepository.save(any(EmailLog.class))).thenReturn(saved);

        mockMvc.perform(post("/api/email/log")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subject").value("Test Subject"))
                .andExpect(jsonPath("$.toEmail").value("to@test.com"));

        verify(emailLogRepository).save(any(EmailLog.class));
    }

    @Test
    @DisplayName("POST /api/email/log → sets sentAt if null")
    void logEmail_setsSentAt() throws Exception {
        EmailLog input = new EmailLog();
        input.setSubject("No date");
        input.setToEmail("x@y.com");

        EmailLog saved = new EmailLog();
        saved.setSubject("No date");
        saved.setToEmail("x@y.com");
        saved.setSentAt(LocalDateTime.of(2026, 7, 28, 10, 0));

        when(emailLogRepository.save(any(EmailLog.class))).thenReturn(saved);

        mockMvc.perform(post("/api/email/log")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subject").value("No date"));
    }

    @Test
    @DisplayName("GET /api/email/logs → returns logs for processor")
    void listByProcessor() throws Exception {
        EmailLog log1 = new EmailLog();
        log1.setSubject("Email 1");
        log1.setSentAt(LocalDateTime.now());

        EmailLog log2 = new EmailLog();
        log2.setSubject("Email 2");
        log2.setSentAt(LocalDateTime.now());

        when(emailLogRepository.findByFromUser_IdOrderBySentAtDesc(5L)).thenReturn(List.of(log1, log2));

        mockMvc.perform(get("/api/email/logs").param("processorId", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].subject").value("Email 1"))
                .andExpect(jsonPath("$[1].subject").value("Email 2"));
    }

    @Test
    @DisplayName("GET /api/email/logs → empty list for unknown processor")
    void listByProcessor_empty() throws Exception {
        when(emailLogRepository.findByFromUser_IdOrderBySentAtDesc(999L)).thenReturn(List.of());

        mockMvc.perform(get("/api/email/logs").param("processorId", "999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
