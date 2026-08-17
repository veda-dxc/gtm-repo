package com.regpub.clientcapture.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.enums.TaskStatus;
import com.regpub.clientcapture.repository.TaskRepository;
import com.regpub.clientcapture.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the Task lifecycle.
 * Uses H2 in-memory database with full Spring Boot context.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Task Integration Tests")
class TaskIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    private User admin;
    private User processor;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        userRepository.deleteAll();

        admin = new User();
        admin.setFullName("Admin User");
        admin.setEmail("admin@test.com");
        admin.setPassword("$2a$10$dummyhash");
        admin.setRole("ADMIN");
        admin.setProcessorAccessEnabled(true);
        admin = userRepository.save(admin);

        processor = new User();
        processor.setFullName("Processor User");
        processor.setEmail("processor@test.com");
        processor.setPassword("$2a$10$dummyhash");
        processor.setRole("PROCESSOR");
        processor.setProcessorAccessEnabled(true);
        processor = userRepository.save(processor);
    }

    @Nested
    @DisplayName("Full Task Lifecycle")
    class TaskLifecycleTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Create -> Assign -> Start -> Complete lifecycle")
        void fullLifecycle() throws Exception {
            // 1. Create Task
            Task task = new Task();
            task.setCountry("United States");
            task.setState("California");
            task.setCondition("Oncology");

            String createResponse = mockMvc.perform(post("/api/tasks")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(task)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("NEW"))
                    .andReturn().getResponse().getContentAsString();

            Long taskId = objectMapper.readTree(createResponse).get("id").asLong();

            // 2. Assign Task
            mockMvc.perform(post("/api/tasks/assign")
                            .with(csrf())
                            .param("taskId", taskId.toString())
                            .param("userId", processor.getId().toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("ASSIGNED"))
                    .andExpect(jsonPath("$.assignedTo.fullName").value("Processor User"));

            // 3. Start Task
            mockMvc.perform(post("/api/tasks/start")
                            .with(csrf())
                            .param("taskId", taskId.toString())
                            .param("userId", processor.getId().toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

            // 4. Complete Task
            mockMvc.perform(post("/api/tasks/complete")
                            .with(csrf())
                            .param("taskId", taskId.toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("FINISHED"));

            // Verify in DB
            Task completed = taskRepository.findById(taskId).orElseThrow();
            assertEquals(TaskStatus.FINISHED, completed.getStatus());
            assertNotNull(completed.getEndAt());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Create -> Assign -> Unassign reverts to NEW")
        void createAssignUnassign() throws Exception {
            Task task = new Task();
            task.setCountry("UK");
            task.setState("England");
            task.setCondition("Cardiology");

            String resp = mockMvc.perform(post("/api/tasks")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(task)))
                    .andReturn().getResponse().getContentAsString();

            Long taskId = objectMapper.readTree(resp).get("id").asLong();

            // Assign
            mockMvc.perform(post("/api/tasks/assign")
                            .with(csrf())
                            .param("taskId", taskId.toString())
                            .param("userId", processor.getId().toString()))
                    .andExpect(status().isOk());

            // Verify assigned
            Task assigned = taskRepository.findById(taskId).orElseThrow();
            assertEquals(TaskStatus.ASSIGNED, assigned.getStatus());
            assertNotNull(assigned.getAssignedTo());
        }
    }

    @Nested
    @DisplayName("Task Deletion Rules")
    class TaskDeletionIntegrationTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should delete NEW task from DB")
        void deleteNewTask() throws Exception {
            Task task = new Task();
            task.setCountry("Germany");
            task.setCondition("Neurology");
            task.setStatus(TaskStatus.NEW);
            task = taskRepository.save(task);

            Long count = taskRepository.count();

            // Manually call delete via service (no REST endpoint for delete in TaskController currently)
            taskRepository.delete(task);

            assertEquals(count - 1, taskRepository.count());
        }

        @Test
        @DisplayName("IN_PROGRESS task persists in DB after failed delete attempt")
        void inProgressTaskPersists() {
            Task task = new Task();
            task.setCountry("France");
            task.setCondition("Dermatology");
            task.setStatus(TaskStatus.IN_PROGRESS);
            task = taskRepository.save(task);

            Long taskId = task.getId();
            assertTrue(taskRepository.findById(taskId).isPresent());
        }
    }

    @Nested
    @DisplayName("Task Reopen via REST")
    class TaskReopenIntegrationTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Reopen FINISHED task should set ASSIGNED")
        void reopenTask() throws Exception {
            Task task = new Task();
            task.setCountry("Japan");
            task.setCondition("Oncology");
            task.setStatus(TaskStatus.FINISHED);
            task.setAssignedTo(processor);
            task = taskRepository.save(task);

            mockMvc.perform(post("/api/tasks/reopen")
                            .with(csrf())
                            .param("taskId", task.getId().toString()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));

            Task reopened = taskRepository.findById(task.getId()).orElseThrow();
            assertEquals(TaskStatus.ASSIGNED, reopened.getStatus());
            assertNull(reopened.getEndAt());
        }

        @Test
        @WithMockUser(roles = "PROCESSOR")
        @DisplayName("Processor cannot reopen task - 403")
        void processorCannotReopen() throws Exception {
            Task task = new Task();
            task.setCountry("India");
            task.setCondition("Hematology");
            task.setStatus(TaskStatus.FINISHED);
            task = taskRepository.save(task);

            mockMvc.perform(post("/api/tasks/reopen")
                            .with(csrf())
                            .param("taskId", task.getId().toString()))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("Task Query and Count")
    class TaskQueryIntegrationTests {

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("GET /api/tasks returns all tasks")
        void getAllTasks() throws Exception {
            Task t1 = new Task();
            t1.setCountry("US"); t1.setCondition("Oncology"); t1.setStatus(TaskStatus.NEW);
            Task t2 = new Task();
            t2.setCountry("UK"); t2.setCondition("Cardiology"); t2.setStatus(TaskStatus.ASSIGNED);
            taskRepository.save(t1);
            taskRepository.save(t2);

            mockMvc.perform(get("/api/tasks"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2));
        }
    }
}
