package com.regpub.clientcapture.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.regpub.clientcapture.entity.ResearchContact;
import com.regpub.clientcapture.entity.ResearchEntry;
import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.enums.TaskStatus;
import com.regpub.clientcapture.repository.TaskRepository;
import com.regpub.clientcapture.repository.UserRepository;
import com.regpub.clientcapture.service.ResearchEntryService;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ResearchEntryController Unit Tests")
class ResearchEntryControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ResearchEntryService service;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ResearchEntryController controller;

    private ObjectMapper objectMapper;
    private Task task;
    private ResearchEntry entry;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules(); // for LocalDateTime

        task = new Task();
        task.setCountry("United States");
        task.setCondition("Oncology");
        task.setStatus(TaskStatus.IN_PROGRESS);

        entry = new ResearchEntry();
        entry.setCompanyName("Pfizer");
        entry.setCompanySize("Large (10000+)");
        entry.setTherapeuticAreas("Oncology");
    }

    private void setId(Object entity, Long id) {
        try {
            var field = entity.getClass().getDeclaredField("id");
            field.setAccessible(true);
            field.set(entity, id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Nested
    @DisplayName("GET /api/tasks/{taskId}/entries")
    class ListEntriesTests {

        @Test
        @DisplayName("Should return entries for a task")
        void list_shouldReturnEntries() throws Exception {
            setId(entry, 1L);
            when(service.findByTaskId(5L)).thenReturn(List.of(entry));

            mockMvc.perform(get("/api/tasks/5/entries"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].companyName").value("Pfizer"));
        }

        @Test
        @DisplayName("Should return empty list when no entries")
        void list_shouldReturnEmpty() throws Exception {
            when(service.findByTaskId(99L)).thenReturn(List.of());

            mockMvc.perform(get("/api/tasks/99/entries"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isEmpty());
        }
    }

    @Nested
    @DisplayName("POST /api/tasks/{taskId}/entries - Create Entry")
    class CreateEntryTests {

        @Test
        @DisplayName("Should create entry with contacts")
        void create_shouldReturn200() throws Exception {
            setId(task, 5L);
            when(taskRepository.findById(5L)).thenReturn(Optional.of(task));
            when(service.save(any(ResearchEntry.class))).thenAnswer(inv -> {
                ResearchEntry e = inv.getArgument(0);
                setId(e, 1L);
                return e;
            });

            ResearchContact contact = new ResearchContact();
            contact.setDesignation("Director");
            contact.setContactName("Jane Doe");
            contact.setEmailId("jane@pfizer.com");

            entry.setContacts(new ArrayList<>(List.of(contact)));

            mockMvc.perform(post("/api/tasks/5/entries")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(entry)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.companyName").value("Pfizer"));
        }
    }

    @Nested
    @DisplayName("PUT /api/tasks/{taskId}/entries/{entryId} - Update Entry")
    class UpdateEntryTests {

        @Test
        @DisplayName("Should update existing entry")
        void update_shouldReturn200() throws Exception {
            setId(task, 5L);
            setId(entry, 1L);
            entry.setTask(task);

            when(taskRepository.findById(5L)).thenReturn(Optional.of(task));
            when(service.findById(1L)).thenReturn(Optional.of(entry));
            when(service.save(any(ResearchEntry.class))).thenAnswer(inv -> inv.getArgument(0));

            ResearchEntry updated = new ResearchEntry();
            updated.setCompanyName("Pfizer Updated");
            updated.setCompanySize("Large (10000+)");
            updated.setTherapeuticAreas("Cardiology");

            mockMvc.perform(put("/api/tasks/5/entries/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updated)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.companyName").value("Pfizer Updated"));
        }

        @Test
        @DisplayName("Should return 404 for non-existent entry")
        void update_shouldReturn404() throws Exception {
            setId(task, 5L);
            when(taskRepository.findById(5L)).thenReturn(Optional.of(task));
            when(service.findById(99L)).thenReturn(Optional.empty());

            mockMvc.perform(put("/api/tasks/5/entries/99")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(entry)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("DELETE /api/tasks/{taskId}/entries/{entryId} - Delete Entry")
    class DeleteEntryTests {

        @Test
        @DisplayName("Should delete entry")
        void delete_shouldReturn200() throws Exception {
            setId(task, 5L);
            setId(entry, 1L);
            entry.setTask(task);

            when(service.findById(1L)).thenReturn(Optional.of(entry));

            mockMvc.perform(delete("/api/tasks/5/entries/1"))
                    .andExpect(status().isOk());

            verify(service).delete(1L);
        }

        @Test
        @DisplayName("Should return 404 if entry does not belong to task")
        void delete_shouldReturn404ForWrongTask() throws Exception {
            setId(entry, 1L);
            Task otherTask = new Task();
            setId(otherTask, 99L);
            entry.setTask(otherTask);

            when(service.findById(1L)).thenReturn(Optional.of(entry));

            mockMvc.perform(delete("/api/tasks/5/entries/1"))
                    .andExpect(status().isNotFound());
        }
    }
}
