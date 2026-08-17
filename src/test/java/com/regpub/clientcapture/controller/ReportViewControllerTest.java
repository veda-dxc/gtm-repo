package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.dto.report.ReportResponse;
import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.enums.TaskStatus;
import com.regpub.clientcapture.service.ReportService;
import com.regpub.clientcapture.service.ResearchEntryService;
import com.regpub.clientcapture.service.TaskService;
import com.regpub.clientcapture.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ReportViewControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ReportService reportService;

    @Mock
    private TaskService taskService;

    @Mock
    private UserService userService;

    @Mock
    private ResearchEntryService researchEntryService;

    @InjectMocks
    private ReportViewController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private Task buildTask(String country, TaskStatus status) {
        Task t = new Task();
        t.setCountry(country);
        t.setStatus(status);
        return t;
    }

    @Test
    @DisplayName("GET /reports/processor-entries → returns view")
    void processorEntriesPage() throws Exception {
        mockMvc.perform(get("/reports/processor-entries"))
                .andExpect(status().isOk())
                .andExpect(view().name("report/processor-entries"));
    }

    @Test
    @DisplayName("GET /reports → returns report page with model attributes")
    void reportPage_noFilters() throws Exception {
        Page<ReportResponse> page = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        when(reportService.getAllSubmissions(0, 10)).thenReturn(page);
        when(taskService.getAll()).thenReturn(List.of());
        when(userService.all()).thenReturn(List.of());
        when(reportService.getSummary()).thenReturn(Map.of());

        mockMvc.perform(get("/reports")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("report/report-dashboard"))
                .andExpect(model().attributeExists("reportsPage"))
                .andExpect(model().attributeExists("summary"))
                .andExpect(model().attributeExists("tasks"))
                .andExpect(model().attributeExists("processors"));
    }

    @Test
    @DisplayName("GET /reports?country=India → filters by country")
    void reportPage_filterByCountry() throws Exception {
        Page<ReportResponse> page = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        when(reportService.getByCountry("India", 0, 10)).thenReturn(page);
        when(taskService.getAll()).thenReturn(List.of());
        when(userService.all()).thenReturn(List.of());
        when(reportService.getSummary()).thenReturn(Map.of());

        mockMvc.perform(get("/reports")
                        .param("country", "India")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("report/report-dashboard"));

        verify(reportService).getByCountry("India", 0, 10);
    }

    @Test
    @DisplayName("POST /reports/tasks/assign → assigns task and redirects")
    void assignTask() throws Exception {
        mockMvc.perform(post("/reports/tasks/assign")
                        .param("taskId", "1")
                        .param("processorUserId", "5"))
                .andExpect(status().is3xxRedirection());

        verify(taskService).assign(1L, 5L);
    }

    @Test
    @DisplayName("POST /reports/tasks/unassign → unassigns task and redirects")
    void unassignTask() throws Exception {
        mockMvc.perform(post("/reports/tasks/unassign")
                        .param("taskId", "1"))
                .andExpect(status().is3xxRedirection());

        verify(taskService).unassign(1L);
    }

    @Test
    @DisplayName("POST /reports/tasks/reopen → reopens task and redirects")
    void reopenTask() throws Exception {
        mockMvc.perform(post("/reports/tasks/reopen")
                        .param("taskId", "1"))
                .andExpect(status().is3xxRedirection());

        verify(taskService).reopen(1L);
    }

    @Test
    @DisplayName("POST /reports/tasks/delete → deletes task and redirects")
    void deleteTask() throws Exception {
        mockMvc.perform(post("/reports/tasks/delete")
                        .param("taskId", "1"))
                .andExpect(status().is3xxRedirection());

        verify(taskService).delete(1L);
    }

    @Test
    @DisplayName("GET /reports/api/tasks/active → returns JSON active tasks")
    void getActiveTasks() throws Exception {
        Task t = buildTask("India", TaskStatus.ASSIGNED);
        when(taskService.getAll()).thenReturn(List.of(t));

        mockMvc.perform(get("/reports/api/tasks/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].country").value("India"));
    }

    @Test
    @DisplayName("GET /reports/api/tasks/completed → returns JSON completed tasks")
    void getCompletedTasks() throws Exception {
        Task t = buildTask("USA", TaskStatus.FINISHED);
        when(taskService.getAll()).thenReturn(List.of(t));

        mockMvc.perform(get("/reports/api/tasks/completed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].country").value("USA"));
    }
}
