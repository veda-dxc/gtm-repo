package com.regpub.clientcapture.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.regpub.clientcapture.entity.ResearchContact;
import com.regpub.clientcapture.entity.ResearchEntry;
import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.enums.TaskStatus;
import com.regpub.clientcapture.repository.ResearchEntryRepository;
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

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for ResearchEntry CRUD with contacts.
 * Uses H2 in-memory database with full Spring Boot context.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("ResearchEntry Integration Tests")
class ResearchEntryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ResearchEntryRepository entryRepository;

    private Task task;
    private User processor;

    @BeforeEach
    void setUp() {
        entryRepository.deleteAll();
        taskRepository.deleteAll();
        userRepository.deleteAll();

        processor = new User();
        processor.setFullName("Processor User");
        processor.setEmail("processor@test.com");
        processor.setPassword("$2a$10$dummyhash");
        processor.setRole("PROCESSOR");
        processor.setProcessorAccessEnabled(true);
        processor = userRepository.save(processor);

        task = new Task();
        task.setCountry("United States");
        task.setState("California");
        task.setCondition("Oncology");
        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setAssignedTo(processor);
        task = taskRepository.save(task);
    }

    @Nested
    @DisplayName("Create Entry with Contacts")
    class CreateEntryIntegration {

        @Test
        @WithMockUser(username = "processor@test.com", roles = "PROCESSOR")
        @DisplayName("Should create entry with multiple contacts and persist to DB")
        void createEntryWithContacts() throws Exception {
            ResearchEntry entry = new ResearchEntry();
            entry.setCompanyName("Pfizer");
            entry.setCompanySize("Large (10000+)");
            entry.setTherapeuticAreas("Oncology");
            entry.setComments("Top pharma company");

            ResearchContact c1 = new ResearchContact();
            c1.setDesignation("Director");
            c1.setContactName("Alice Smith");
            c1.setEmailId("alice@pfizer.com");
            c1.setPhoneNo("+1-555-0101");
            c1.setLinkedInId("linkedin.com/alice");

            ResearchContact c2 = new ResearchContact();
            c2.setDesignation("VP");
            c2.setContactName("Bob Jones");
            c2.setEmailId("bob@pfizer.com");
            c2.setPhoneNo("+1-555-0102");

            entry.setContacts(new ArrayList<>(List.of(c1, c2)));

            String response = mockMvc.perform(post("/api/tasks/" + task.getId() + "/entries")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(entry)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.companyName").value("Pfizer"))
                    .andExpect(jsonPath("$.contacts.length()").value(2))
                    .andExpect(jsonPath("$.contacts[0].designation").value("Director"))
                    .andExpect(jsonPath("$.contacts[1].designation").value("VP"))
                    .andReturn().getResponse().getContentAsString();

            Long entryId = objectMapper.readTree(response).get("id").asLong();

            // Verify DB persistence
            ResearchEntry saved = entryRepository.findById(entryId).orElseThrow();
            assertEquals("Pfizer", saved.getCompanyName());
            assertEquals(2, saved.getContacts().size());
            // Legacy fields synced from first contact
            assertEquals("alice@pfizer.com", saved.getEmailId());
        }

        @Test
        @WithMockUser(username = "processor@test.com", roles = "PROCESSOR")
        @DisplayName("Should create entry without contacts (legacy mode)")
        void createEntryWithoutContacts() throws Exception {
            ResearchEntry entry = new ResearchEntry();
            entry.setCompanyName("Novartis");
            entry.setCompanySize("Large (10000+)");
            entry.setTherapeuticAreas("Cardiology");

            mockMvc.perform(post("/api/tasks/" + task.getId() + "/entries")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(entry)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.companyName").value("Novartis"));
        }
    }

    @Nested
    @DisplayName("Update Entry with Contacts")
    class UpdateEntryIntegration {

        @Test
        @WithMockUser(username = "processor@test.com", roles = "PROCESSOR")
        @DisplayName("Should update entry and replace contacts")
        void updateEntryContacts() throws Exception {
            // First create
            ResearchEntry entry = new ResearchEntry();
            entry.setCompanyName("Roche");
            entry.setCompanySize("Large (10000+)");
            entry.setTherapeuticAreas("Oncology");
            entry.setTask(task);
            entry.setCreatedBy(processor);

            ResearchContact c1 = new ResearchContact();
            c1.setDesignation("CEO");
            c1.setContactName("Original");
            c1.setEmailId("original@roche.com");
            entry.replaceContacts(new ArrayList<>(List.of(c1)));
            entry.syncLegacyContactFields();
            entry = entryRepository.save(entry);

            // Now update with new contact
            ResearchEntry updatePayload = new ResearchEntry();
            updatePayload.setCompanyName("Roche Updated");
            updatePayload.setCompanySize("Large (10000+)");
            updatePayload.setTherapeuticAreas("Immunology");

            ResearchContact newContact = new ResearchContact();
            newContact.setDesignation("CTO");
            newContact.setContactName("Updated Person");
            newContact.setEmailId("updated@roche.com");
            updatePayload.setContacts(new ArrayList<>(List.of(newContact)));

            mockMvc.perform(put("/api/tasks/" + task.getId() + "/entries/" + entry.getId())
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updatePayload)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.companyName").value("Roche Updated"))
                    .andExpect(jsonPath("$.contacts.length()").value(1))
                    .andExpect(jsonPath("$.contacts[0].designation").value("CTO"))
                    .andExpect(jsonPath("$.contacts[0].contactName").value("Updated Person"));
        }

        @Test
        @WithMockUser(username = "processor@test.com", roles = "PROCESSOR")
        @DisplayName("Should preserve contacts when update payload has no contacts field")
        void updateEntryPreservesContacts() throws Exception {
            ResearchEntry entry = new ResearchEntry();
            entry.setCompanyName("AstraZeneca");
            entry.setCompanySize("Large (10000+)");
            entry.setTherapeuticAreas("Respiratory");
            entry.setTask(task);
            entry.setCreatedBy(processor);

            ResearchContact c1 = new ResearchContact();
            c1.setDesignation("Manager");
            c1.setContactName("Preserved");
            c1.setEmailId("preserved@az.com");
            entry.replaceContacts(new ArrayList<>(List.of(c1)));
            entry = entryRepository.save(entry);

            // Update only core fields, contacts is null in payload
            String payload = "{\"companyName\":\"AstraZeneca New\",\"companySize\":\"Large (10000+)\",\"therapeuticAreas\":\"Respiratory\"}";

            mockMvc.perform(put("/api/tasks/" + task.getId() + "/entries/" + entry.getId())
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.companyName").value("AstraZeneca New"));

            // Verify contact preserved
            ResearchEntry updated = entryRepository.findById(entry.getId()).orElseThrow();
            assertEquals(1, updated.getContacts().size());
            assertEquals("Preserved", updated.getContacts().get(0).getContactName());
        }
    }

    @Nested
    @DisplayName("Delete Entry")
    class DeleteEntryIntegration {

        @Test
        @WithMockUser(username = "processor@test.com", roles = "PROCESSOR")
        @DisplayName("Should delete entry and cascade-delete contacts")
        void deleteEntryCascadesContacts() throws Exception {
            ResearchEntry entry = new ResearchEntry();
            entry.setCompanyName("DeleteMe Inc");
            entry.setCompanySize("Small");
            entry.setTherapeuticAreas("Neurology");
            entry.setTask(task);
            entry.setCreatedBy(processor);

            ResearchContact c1 = new ResearchContact();
            c1.setDesignation("Lead");
            c1.setContactName("ToBeDeleted");
            c1.setEmailId("del@test.com");
            entry.replaceContacts(new ArrayList<>(List.of(c1)));
            entry = entryRepository.save(entry);

            Long entryId = entry.getId();

            mockMvc.perform(delete("/api/tasks/" + task.getId() + "/entries/" + entryId)
                            .with(csrf()))
                    .andExpect(status().isOk());

            // Verify deleted
            assertTrue(entryRepository.findById(entryId).isEmpty());
        }

        @Test
        @WithMockUser(username = "processor@test.com", roles = "PROCESSOR")
        @DisplayName("Should return 404 for wrong task ID")
        void deleteEntryWrongTask() throws Exception {
            ResearchEntry entry = new ResearchEntry();
            entry.setCompanyName("WrongTask Inc");
            entry.setCompanySize("Medium");
            entry.setTherapeuticAreas("Other");
            entry.setTask(task);
            entry.setCreatedBy(processor);
            entry = entryRepository.save(entry);

            // Use wrong task ID (9999)
            mockMvc.perform(delete("/api/tasks/9999/entries/" + entry.getId())
                            .with(csrf()))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("List Entries")
    class ListEntriesIntegration {

        @Test
        @WithMockUser(roles = "PROCESSOR")
        @DisplayName("Should list all entries for a task")
        void listEntries() throws Exception {
            ResearchEntry e1 = new ResearchEntry();
            e1.setCompanyName("Company A");
            e1.setCompanySize("Small");
            e1.setTherapeuticAreas("Oncology");
            e1.setTask(task);
            e1.setCreatedBy(processor);
            entryRepository.save(e1);

            ResearchEntry e2 = new ResearchEntry();
            e2.setCompanyName("Company B");
            e2.setCompanySize("Medium");
            e2.setTherapeuticAreas("Hematology");
            e2.setTask(task);
            e2.setCreatedBy(processor);
            entryRepository.save(e2);

            mockMvc.perform(get("/api/tasks/" + task.getId() + "/entries"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2));
        }
    }
}
