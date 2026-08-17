package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.enums.TaskStatus;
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

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminDashboardControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TaskService taskService;

    @InjectMocks
    private AdminDashboardController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("GET /admin/dashboard → returns dashboard view with counts")
    void dashboard_returnsViewWithCounts() throws Exception {
        when(taskService.count()).thenReturn(50L);
        when(taskService.countByStatus(TaskStatus.NEW)).thenReturn(0L);
        when(taskService.countByStatus(TaskStatus.ASSIGNED)).thenReturn(10L);
        when(taskService.countByStatus(TaskStatus.IN_PROGRESS)).thenReturn(15L);
        when(taskService.countByStatus(TaskStatus.FINISHED)).thenReturn(25L);

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attribute("totalTasks", 50L))
                .andExpect(model().attribute("assignedTasks", 10L))
                .andExpect(model().attribute("inProgressTasks", 15L))
                .andExpect(model().attribute("completedTasks", 25L));
    }

    @Test
    @DisplayName("GET /admin/dashboard → verifies service calls")
    void dashboard_verifiesServiceCalls() throws Exception {
        when(taskService.count()).thenReturn(0L);
        when(taskService.countByStatus(any())).thenReturn(0L);

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk());

        verify(taskService).count();
        verify(taskService).countByStatus(TaskStatus.ASSIGNED);
        verify(taskService).countByStatus(TaskStatus.IN_PROGRESS);
        verify(taskService).countByStatus(TaskStatus.FINISHED);
    }

    @Test
    @DisplayName("GET /admin/dashboard → zero tasks returns all zeros")
    void dashboard_zeroTasks() throws Exception {
        when(taskService.count()).thenReturn(0L);
        when(taskService.countByStatus(any())).thenReturn(0L);

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("totalTasks", 0L))
                .andExpect(model().attribute("assignedTasks", 0L))
                .andExpect(model().attribute("inProgressTasks", 0L))
                .andExpect(model().attribute("completedTasks", 0L));
    }
}
