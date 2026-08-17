package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.entity.ResearchEntry;
import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.repository.EmailLogRepository;
import com.regpub.clientcapture.repository.TaskRepository;
import com.regpub.clientcapture.repository.UserRepository;
import com.regpub.clientcapture.service.ResearchEntryService;
import com.regpub.clientcapture.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProcessorTaskControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TaskService taskService;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ResearchEntryService researchEntryService;

    @Mock
    private EmailLogRepository emailLogRepository;

    @InjectMocks
    private ProcessorTaskController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("GET /tasks/entries → returns entries view")
    void viewAllEntries() throws Exception {
        ResearchEntry e1 = new ResearchEntry();
        e1.setCompanyName("Corp A");
        when(researchEntryService.findAllOrderByCreatedAtDesc()).thenReturn(List.of(e1));

        mockMvc.perform(get("/tasks/entries"))
                .andExpect(status().isOk())
                .andExpect(view().name("tasks/entries"))
                .andExpect(model().attributeExists("entries"));
    }

    @Test
    @DisplayName("GET /tasks/complete → redirects to start page")
    void completeTask_redirects() throws Exception {
        mockMvc.perform(get("/tasks/complete").param("taskId", "42"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks/start?taskId=42"));
    }

    @Test
    @DisplayName("POST /api/tasks/complete → success returns JSON")
    void completeTaskApi_success() throws Exception {
        when(researchEntryService.findByTaskId(1L)).thenReturn(List.of(new ResearchEntry()));
        when(taskService.complete(1L)).thenReturn(new Task());

        mockMvc.perform(post("/tasks/api/tasks/complete").param("taskId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Task completed successfully"));

        verify(researchEntryService).findByTaskId(1L);
        verify(taskService).complete(1L);
    }

    @Test
    @DisplayName("POST /api/tasks/complete → validation failure when no entries")
    void completeTaskApi_failure() throws Exception {
        when(researchEntryService.findByTaskId(999L)).thenReturn(List.of());

        mockMvc.perform(post("/tasks/api/tasks/complete").param("taskId", "999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Add at least one entry in the Entry List before completing this task"));

        verify(researchEntryService).findByTaskId(999L);
        verify(taskService, never()).complete(999L);
    }

    @Test
    @DisplayName("POST /api/tasks/complete → service failure returns 400")
    void completeTaskApi_serviceFailure() throws Exception {
        when(researchEntryService.findByTaskId(999L)).thenReturn(List.of(new ResearchEntry()));
        when(taskService.complete(999L)).thenThrow(new RuntimeException("Not found"));

        mockMvc.perform(post("/tasks/api/tasks/complete").param("taskId", "999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Not found"));
    }

    @Test
    @DisplayName("GET /tasks/entries → empty list")
    void viewAllEntries_empty() throws Exception {
        when(researchEntryService.findAllOrderByCreatedAtDesc()).thenReturn(List.of());

        mockMvc.perform(get("/tasks/entries"))
                .andExpect(status().isOk())
                .andExpect(view().name("tasks/entries"));
    }
}
