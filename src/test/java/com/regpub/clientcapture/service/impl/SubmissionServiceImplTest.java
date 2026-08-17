package com.regpub.clientcapture.service.impl;

import com.regpub.clientcapture.entity.ResearchSubmission;
import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.enums.TaskStatus;
import com.regpub.clientcapture.repository.ResearchSubmissionRepository;
import com.regpub.clientcapture.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceImplTest {

    @Mock private TaskRepository taskRepo;
    @Mock private ResearchSubmissionRepository subRepo;

    @InjectMocks
    private SubmissionServiceImpl service;

    private Task task;
    private ResearchSubmission submission;

    @BeforeEach
    void setup() {
        task = new Task();
        task.setCountry("India");
        task.setCondition("Diabetes");
        task.setStatus(TaskStatus.IN_PROGRESS);

        submission = new ResearchSubmission();
        submission.setCompanyName("TestCorp");
        submission.setContactName("John");
    }

    @Test
    @DisplayName("Successful submission → sets business key, marks task FINISHED")
    void submit_success() {
        when(taskRepo.findById(1L)).thenReturn(Optional.of(task));
        when(subRepo.existsByTaskId(1L)).thenReturn(false);
        when(subRepo.existsByBusinessKey("india|diabetes")).thenReturn(false);
        when(taskRepo.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));
        when(subRepo.save(any(ResearchSubmission.class))).thenAnswer(i -> i.getArgument(0));

        ResearchSubmission result = service.submit(1L, submission);

        assertEquals("india|diabetes", result.getBusinessKey());
        assertEquals(task, result.getTask());
        assertEquals(TaskStatus.FINISHED, task.getStatus());
        verify(taskRepo).save(task);
        verify(subRepo).save(submission);
    }

    @Test
    @DisplayName("Task not found → throws NoSuchElementException")
    void submit_taskNotFound() {
        when(taskRepo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.submit(99L, submission));
    }

    @Test
    @DisplayName("Already submitted for task → throws RuntimeException")
    void submit_alreadySubmitted() {
        when(taskRepo.findById(1L)).thenReturn(Optional.of(task));
        when(subRepo.existsByTaskId(1L)).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.submit(1L, submission));
        assertTrue(ex.getMessage().contains("Already submitted"));
    }

    @Test
    @DisplayName("Duplicate business key → throws RuntimeException")
    void submit_duplicateBusinessKey() {
        when(taskRepo.findById(1L)).thenReturn(Optional.of(task));
        when(subRepo.existsByTaskId(1L)).thenReturn(false);
        when(subRepo.existsByBusinessKey("india|diabetes")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.submit(1L, submission));
        assertTrue(ex.getMessage().contains("Duplicate"));
    }
}
