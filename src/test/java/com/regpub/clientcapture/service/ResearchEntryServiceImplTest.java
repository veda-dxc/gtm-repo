package com.regpub.clientcapture.service;

import com.regpub.clientcapture.entity.ResearchContact;
import com.regpub.clientcapture.entity.ResearchEntry;
import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.enums.TaskStatus;
import com.regpub.clientcapture.repository.ResearchEntryRepository;
import com.regpub.clientcapture.service.impl.ResearchEntryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ResearchEntryServiceImpl Unit Tests")
class ResearchEntryServiceImplTest {

    @Mock
    private ResearchEntryRepository repo;

    @InjectMocks
    private ResearchEntryServiceImpl service;

    private ResearchEntry entry;
    private Task task;
    private User processor;

    @BeforeEach
    void setUp() {
        task = new Task();
        task.setCountry("United States");
        task.setCondition("Oncology");
        task.setStatus(TaskStatus.IN_PROGRESS);

        processor = new User();
        processor.setFullName("John Processor");
        processor.setEmail("john@example.com");
        processor.setRole("PROCESSOR");

        entry = new ResearchEntry();
        entry.setCompanyName("Pfizer");
        entry.setCompanySize("Large (10000+)");
        entry.setTherapeuticAreas("Oncology");
        entry.setTask(task);
        entry.setCreatedBy(processor);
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
    @DisplayName("Save Entry")
    class SaveEntryTests {

        @Test
        @DisplayName("Should save entry with all fields")
        void save_shouldPersistEntry() {
            when(repo.save(any(ResearchEntry.class))).thenAnswer(inv -> {
                ResearchEntry e = inv.getArgument(0);
                setId(e, 1L);
                return e;
            });

            ResearchEntry result = service.save(entry);

            assertNotNull(result.getId());
            assertEquals("Pfizer", result.getCompanyName());
            verify(repo).save(entry);
        }

        @Test
        @DisplayName("Should save entry with contacts")
        void save_shouldPersistWithContacts() {
            ResearchContact contact = new ResearchContact();
            contact.setDesignation("Director");
            contact.setContactName("Jane Doe");
            contact.setEmailId("jane@pfizer.com");
            contact.setPhoneNo("+1234567890");

            List<ResearchContact> contacts = new ArrayList<>();
            contacts.add(contact);
            entry.setContacts(contacts);

            when(repo.save(any(ResearchEntry.class))).thenAnswer(inv -> inv.getArgument(0));

            ResearchEntry result = service.save(entry);

            assertNotNull(result.getContacts());
            assertEquals(1, result.getContacts().size());
            assertEquals("Director", result.getContacts().get(0).getDesignation());
        }
    }

    @Nested
    @DisplayName("Find Entries")
    class FindEntryTests {

        @Test
        @DisplayName("Should find entries by task ID")
        void findByTaskId_shouldReturnEntries() {
            setId(entry, 1L);
            when(repo.findByTask_IdOrderByIdAsc(5L)).thenReturn(List.of(entry));

            List<ResearchEntry> result = service.findByTaskId(5L);

            assertEquals(1, result.size());
            assertEquals("Pfizer", result.get(0).getCompanyName());
        }

        @Test
        @DisplayName("Should return empty list if no entries for task")
        void findByTaskId_shouldReturnEmpty() {
            when(repo.findByTask_IdOrderByIdAsc(99L)).thenReturn(List.of());

            List<ResearchEntry> result = service.findByTaskId(99L);

            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Should find entry by ID")
        void findById_shouldReturnEntry() {
            setId(entry, 1L);
            when(repo.findById(1L)).thenReturn(Optional.of(entry));

            Optional<ResearchEntry> result = service.findById(1L);

            assertTrue(result.isPresent());
            assertEquals("Pfizer", result.get().getCompanyName());
        }

        @Test
        @DisplayName("Should return empty for non-existent ID")
        void findById_shouldReturnEmptyForMissingId() {
            when(repo.findById(99L)).thenReturn(Optional.empty());

            Optional<ResearchEntry> result = service.findById(99L);

            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Should find entries by creator ID")
        void findByCreatorId_shouldReturnEntries() {
            setId(entry, 1L);
            when(repo.findByCreatedBy_IdOrderByCreatedAtDesc(10L)).thenReturn(List.of(entry));

            List<ResearchEntry> result = service.findByCreatorId(10L);

            assertEquals(1, result.size());
        }
    }

    @Nested
    @DisplayName("Delete Entry")
    class DeleteEntryTests {

        @Test
        @DisplayName("Should delete entry by ID")
        void delete_shouldCallRepo() {
            service.delete(1L);

            verify(repo).deleteById(1L);
        }
    }

    @Nested
    @DisplayName("Export Report Rows")
    class ExportReportTests {

        @Test
        @DisplayName("Should generate export rows with contacts")
        void getProcessorEntryExportRows_withContacts() {
            setId(entry, 1L);
            setId(task, 5L);
            task.setAssignedAt(LocalDateTime.of(2025, 1, 1, 9, 0));
            task.setEndAt(LocalDateTime.of(2025, 1, 1, 17, 0));

            ResearchContact contact = new ResearchContact();
            contact.setDesignation("VP");
            contact.setContactName("Alice");
            contact.setEmailId("alice@pfizer.com");
            contact.setPhoneNo("+111");
            contact.setLinkedInId("linkedin.com/alice");
            contact.setResearchEntry(entry);

            List<ResearchContact> contacts = new ArrayList<>();
            contacts.add(contact);
            entry.replaceContacts(contacts);

            when(repo.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(entry));

            var rows = service.getProcessorEntryExportRows();

            assertEquals(1, rows.size());
            assertEquals("Pfizer", rows.get(0).getCompanyName());
            assertEquals("Alice", rows.get(0).getContactName());
            assertEquals("alice@pfizer.com", rows.get(0).getEmail());
        }

        @Test
        @DisplayName("Should generate fallback row when no contacts")
        void getProcessorEntryExportRows_withoutContacts() {
            setId(entry, 1L);
            setId(task, 5L);
            entry.setEmailId("legacy@pfizer.com");
            entry.setPhoneNo("+000");

            when(repo.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(entry));

            var rows = service.getProcessorEntryExportRows();

            assertEquals(1, rows.size());
            assertEquals("legacy@pfizer.com", rows.get(0).getEmail());
        }
    }
}
