package com.regpub.clientcapture.service.impl;

import com.regpub.clientcapture.dto.report.ReportResponse;
import com.regpub.clientcapture.entity.ResearchSubmission;
import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.enums.TaskStatus;
import com.regpub.clientcapture.repository.ResearchSubmissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock
    private ResearchSubmissionRepository repo;

    @InjectMocks
    private ReportServiceImpl service;

    private ResearchSubmission submission;
    private Task task;

    @BeforeEach
    void setup() {
        task = new Task();
        task.setCountry("India");
        task.setState("Maharashtra");
        task.setCondition("Cancer");
        task.setStatus(TaskStatus.FINISHED);
        task.setAssignedAt(LocalDateTime.of(2025, 6, 1, 10, 0));
        task.setEndAt(LocalDateTime.of(2025, 6, 2, 14, 30));
        task.setModifiedAt(LocalDateTime.of(2025, 6, 2, 14, 30));

        submission = new ResearchSubmission();
        submission.setTask(task);
        submission.setContactName("Alice");
        submission.setEmail("alice@test.com");
        submission.setCompanyName("PharmaCo");
        submission.setDesignation("VP");
    }

    @Nested
    @DisplayName("getAllSubmissions()")
    class GetAllSubmissionsTests {

        @Test
        @DisplayName("Returns mapped page")
        void returnsMappedPage() {
            Page<ResearchSubmission> page = new PageImpl<>(List.of(submission));
            when(repo.findAllByOrderByIdDesc(any(Pageable.class))).thenReturn(page);

            Page<ReportResponse> result = service.getAllSubmissions(0, 10);

            assertEquals(1, result.getTotalElements());
            ReportResponse r = result.getContent().get(0);
            assertEquals("India", r.getCountry());
            assertEquals("Maharashtra", r.getState());
            assertEquals("Cancer", r.getCondition());
            assertEquals("Alice", r.getContactName());
            assertEquals("alice@test.com", r.getEmail());
            assertEquals("PharmaCo", r.getCompanyName());
        }
    }

    @Nested
    @DisplayName("Filter methods")
    class FilterTests {

        @Test
        @DisplayName("getByCountry delegates correctly")
        void getByCountry() {
            Page<ResearchSubmission> page = new PageImpl<>(List.of(submission));
            when(repo.findByTask_CountryIgnoreCase(eq("India"), any(Pageable.class))).thenReturn(page);

            Page<ReportResponse> result = service.getByCountry("India", 0, 10);
            assertEquals(1, result.getTotalElements());
        }

        @Test
        @DisplayName("getByCondition delegates correctly")
        void getByCondition() {
            Page<ResearchSubmission> page = new PageImpl<>(List.of(submission));
            when(repo.findByTask_ConditionIgnoreCase(eq("Cancer"), any(Pageable.class))).thenReturn(page);

            Page<ReportResponse> result = service.getByCondition("Cancer", 0, 10);
            assertEquals(1, result.getTotalElements());
        }

        @Test
        @DisplayName("getByProcessor delegates correctly")
        void getByProcessor() {
            Page<ResearchSubmission> page = new PageImpl<>(List.of(submission));
            when(repo.findByTask_AssignedTo_Id(eq(5L), any(Pageable.class))).thenReturn(page);

            Page<ReportResponse> result = service.getByProcessor(5L, 0, 10);
            assertEquals(1, result.getTotalElements());
        }
    }

    @Nested
    @DisplayName("getSummary()")
    class SummaryTests {

        @Test
        @DisplayName("Returns summary map with counts")
        void returnsSummary() {
            when(repo.count()).thenReturn(50L);
            when(repo.countByTask_CountryIgnoreCase("India")).thenReturn(20L);

            Map<String, Long> summary = service.getSummary();

            assertEquals(50L, summary.get("totalSubmissions"));
            assertEquals(20L, summary.get("indiaCount"));
        }
    }

    @Nested
    @DisplayName("Time taken calculation")
    class TimeTakenTests {

        @Test
        @DisplayName("Days + hours + minutes format")
        void daysHoursMinutes() {
            task.setAssignedAt(LocalDateTime.of(2025, 1, 1, 0, 0));
            task.setEndAt(LocalDateTime.of(2025, 1, 3, 5, 45)); // 2d 5h 45m

            Page<ResearchSubmission> page = new PageImpl<>(List.of(submission));
            when(repo.findAllByOrderByIdDesc(any(Pageable.class))).thenReturn(page);

            Page<ReportResponse> result = service.getAllSubmissions(0, 10);
            assertEquals("2d 5h 45m", result.getContent().get(0).getTimeTaken());
        }

        @Test
        @DisplayName("Hours + minutes format (no days)")
        void hoursMinutes() {
            task.setAssignedAt(LocalDateTime.of(2025, 1, 1, 10, 0));
            task.setEndAt(LocalDateTime.of(2025, 1, 1, 15, 30)); // 5h 30m

            Page<ResearchSubmission> page = new PageImpl<>(List.of(submission));
            when(repo.findAllByOrderByIdDesc(any(Pageable.class))).thenReturn(page);

            Page<ReportResponse> result = service.getAllSubmissions(0, 10);
            assertEquals("5h 30m", result.getContent().get(0).getTimeTaken());
        }

        @Test
        @DisplayName("Minutes only format")
        void minutesOnly() {
            task.setAssignedAt(LocalDateTime.of(2025, 1, 1, 10, 0));
            task.setEndAt(LocalDateTime.of(2025, 1, 1, 10, 45)); // 45m

            Page<ResearchSubmission> page = new PageImpl<>(List.of(submission));
            when(repo.findAllByOrderByIdDesc(any(Pageable.class))).thenReturn(page);

            Page<ReportResponse> result = service.getAllSubmissions(0, 10);
            assertEquals("45m", result.getContent().get(0).getTimeTaken());
        }

        @Test
        @DisplayName("Null timestamps → empty time taken")
        void nullTimestamps() {
            task.setAssignedAt(null);
            task.setEndAt(null);

            Page<ResearchSubmission> page = new PageImpl<>(List.of(submission));
            when(repo.findAllByOrderByIdDesc(any(Pageable.class))).thenReturn(page);

            Page<ReportResponse> result = service.getAllSubmissions(0, 10);
            assertEquals("", result.getContent().get(0).getTimeTaken());
        }
    }
}
