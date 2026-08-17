package com.regpub.clientcapture.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.enums.TaskStatus;
import com.regpub.clientcapture.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TaskController Unit Tests")
class TaskControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TaskService taskService;

    @InjectMocks
    private TaskController taskController;

    private ObjectMapper objectMapper;
    private Task sampleTask;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(taskController).build();
        objectMapper = new ObjectMapper();

        sampleTask = new Task();
        sampleTask.setCountry("United States");
        sampleTask.setState("California");
        sampleTask.setCondition("Oncology");
        sampleTask.setStatus(TaskStatus.NEW);
    }

    @Nested
    @DisplayName("POST /api/tasks - Create Task")
    class CreateTaskTests {

        @Test
        @DisplayName("Should create a new task")
        void create_shouldReturn200() throws Exception {
            when(taskService.create(any(Task.class))).thenReturn(sampleTask);

            mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(sampleTask)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.country").value("United States"))
                    .andExpect(jsonPath("$.condition").value("Oncology"));
        }
    }

    @Nested
    @DisplayName("POST /api/tasks/assign - Assign Task")
    class AssignTaskTests {

        @Test
        @DisplayName("Should assign task to processor")
        void assign_shouldReturn200() throws Exception {
            sampleTask.setStatus(TaskStatus.ASSIGNED);
            when(taskService.assign(1L, 10L)).thenReturn(sampleTask);

            mockMvc.perform(post("/api/tasks/assign")
                            .param("taskId", "1")
                            .param("userId", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("ASSIGNED"));
        }
    }

    @Nested
    @DisplayName("POST /api/tasks/start - Start Task")
    class StartTaskTests {

        @Test
        @DisplayName("Should start task")
        void start_shouldReturn200() throws Exception {
            sampleTask.setStatus(TaskStatus.IN_PROGRESS);
            when(taskService.start(1L, 10L)).thenReturn(sampleTask);

            mockMvc.perform(post("/api/tasks/start")
                            .param("taskId", "1")
                            .param("userId", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        }
    }

    @Nested
    @DisplayName("POST /api/tasks/complete - Complete Task")
    class CompleteTaskTests {

        @Test
        @DisplayName("Should complete task")
        void complete_shouldReturn200() throws Exception {
            sampleTask.setStatus(TaskStatus.FINISHED);
            when(taskService.complete(1L)).thenReturn(sampleTask);

            mockMvc.perform(post("/api/tasks/complete")
                            .param("taskId", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("FINISHED"));
        }
    }

    @Nested
    @DisplayName("GET /api/tasks - List Tasks")
    class ListTaskTests {

        @Test
        @DisplayName("Should return all tasks")
        void getAll_shouldReturn200() throws Exception {
            when(taskService.getAll()).thenReturn(List.of(sampleTask));

            mockMvc.perform(get("/api/tasks"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].country").value("United States"));
        }

        @Test
        @DisplayName("Should return empty list when no tasks")
        void getAll_shouldReturnEmptyList() throws Exception {
            when(taskService.getAll()).thenReturn(List.of());

            mockMvc.perform(get("/api/tasks"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isEmpty());
        }
    }
}
