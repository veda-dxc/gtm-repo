package com.regpub.clientcapture.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.regpub.clientcapture.entity.ResearchSubmission;
import com.regpub.clientcapture.service.SubmissionService;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class SubmissionControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private SubmissionService submissionService;

    @InjectMocks
    private SubmissionController submissionController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(submissionController).build();
    }

    @Test
    @DisplayName("POST /api/submissions?taskId=1 → submits and returns result")
    void submit_success() throws Exception {
        ResearchSubmission input = new ResearchSubmission();
        input.setCompanyName("TestCorp");
        input.setContactName("Alice");
        input.setEmail("alice@test.com");

        ResearchSubmission saved = new ResearchSubmission();
        saved.setCompanyName("TestCorp");
        saved.setContactName("Alice");
        saved.setEmail("alice@test.com");
        saved.setBusinessKey("india|cancer");

        when(submissionService.submit(eq(1L), any(ResearchSubmission.class))).thenReturn(saved);

        mockMvc.perform(post("/api/submissions")
                        .param("taskId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("TestCorp"))
                .andExpect(jsonPath("$.businessKey").value("india|cancer"));

        verify(submissionService).submit(eq(1L), any(ResearchSubmission.class));
    }

    @Test
    @DisplayName("POST /api/submissions → returns submission with business key")
    void submit_returnsBusinessKey() throws Exception {
        ResearchSubmission input = new ResearchSubmission();
        input.setCompanyName("Corp");

        ResearchSubmission saved = new ResearchSubmission();
        saved.setCompanyName("Corp");
        saved.setBusinessKey("usa|diabetes");

        when(submissionService.submit(eq(2L), any(ResearchSubmission.class))).thenReturn(saved);

        mockMvc.perform(post("/api/submissions")
                        .param("taskId", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.businessKey").value("usa|diabetes"));
    }
}
