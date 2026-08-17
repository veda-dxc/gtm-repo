package com.regpub.clientcapture.service;

import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.enums.TaskStatus;
import com.regpub.clientcapture.repository.TaskRepository;
import com.regpub.clientcapture.repository.UserRepository;
import com.regpub.clientcapture.service.impl.TaskServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TaskServiceImpl Unit Tests")
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepo;

    @Mock
    private UserRepository userRepo;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Task task;
    private User processor;

    @BeforeEach
    void setUp() {
        task = new Task();
        task.setCountry("United States");
        task.setState("California");
        task.setCondition("Oncology");

        processor = new User();
        processor.setFullName("John Processor");
        processor.setEmail("john@example.com");
        processor.setRole("PROCESSOR");
    }

    // --- Helper to set private id field via reflection ---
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
    @DisplayName("Create Task")
    class CreateTaskTests {

        @Test
        @DisplayName("Should create task with NEW status")
        void create_shouldSetStatusToNew() {
            when(taskRepo.save(any(Task.class))).thenAnswer(inv -> {
                Task t = inv.getArgument(0);
                setId(t, 1L);
                return t;
            });

            Task result = taskService.create(task);

            assertEquals(TaskStatus.NEW, result.getStatus());
            verify(taskRepo).save(task);
        }

        @Test
        @DisplayName("Should preserve country and condition on create")
        void create_shouldPreserveFields() {
            when(taskRepo.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

            Task result = taskService.create(task);

            assertEquals("United States", result.getCountry());
            assertEquals("Oncology", result.getCondition());
        }
    }

    @Nested
    @DisplayName("Assign Task")
    class AssignTaskTests {

        @Test
        @DisplayName("Should assign task to a processor")
        void assign_shouldSetAssignedTo() {
            setId(task, 1L);
            setId(processor, 10L);
            task.setStatus(TaskStatus.NEW);

            when(taskRepo.findById(1L)).thenReturn(Optional.of(task));
            when(userRepo.findById(10L)).thenReturn(Optional.of(processor));
            when(taskRepo.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

            Task result = taskService.assign(1L, 10L);

            assertEquals(TaskStatus.ASSIGNED, result.getStatus());
            assertEquals(processor, result.getAssignedTo());
            assertNotNull(result.getAssignedAt());
        }

        @Test
        @DisplayName("Should throw if user is not a processor")
        void assign_shouldThrowIfNotProcessor() {
            setId(task, 1L);
            User admin = new User();
            setId(admin, 20L);
            admin.setRole("ADMIN");

            when(taskRepo.findById(1L)).thenReturn(Optional.of(task));
            when(userRepo.findById(20L)).thenReturn(Optional.of(admin));

            assertThrows(RuntimeException.class, () -> taskService.assign(1L, 20L));
        }

        @Test
        @DisplayName("Should throw if task not found")
        void assign_shouldThrowIfTaskNotFound() {
            when(taskRepo.findById(99L)).thenReturn(Optional.empty());

            assertThrows(Exception.class, () -> taskService.assign(99L, 10L));
        }

        @Test
        @DisplayName("Should throw if user not found")
        void assign_shouldThrowIfUserNotFound() {
            setId(task, 1L);
            when(taskRepo.findById(1L)).thenReturn(Optional.of(task));
            when(userRepo.findById(99L)).thenReturn(Optional.empty());

            assertThrows(Exception.class, () -> taskService.assign(1L, 99L));
        }
    }

    @Nested
    @DisplayName("Start Task")
    class StartTaskTests {

        @Test
        @DisplayName("Should start task and set IN_PROGRESS")
        void start_shouldSetInProgress() {
            setId(task, 1L);
            setId(processor, 10L);
            task.setAssignedTo(processor);
            task.setStatus(TaskStatus.ASSIGNED);

            when(taskRepo.findById(1L)).thenReturn(Optional.of(task));
            when(taskRepo.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

            Task result = taskService.start(1L, 10L);

            assertEquals(TaskStatus.IN_PROGRESS, result.getStatus());
        }

        @Test
        @DisplayName("Should throw if user is not the assignee")
        void start_shouldThrowIfNotAssigned() {
            setId(task, 1L);
            setId(processor, 10L);
            task.setAssignedTo(processor);

            when(taskRepo.findById(1L)).thenReturn(Optional.of(task));

            assertThrows(RuntimeException.class, () -> taskService.start(1L, 99L));
        }
    }

    @Nested
    @DisplayName("Complete Task")
    class CompleteTaskTests {

        @Test
        @DisplayName("Should set status to FINISHED and endAt")
        void complete_shouldSetFinished() {
            setId(task, 1L);
            task.setStatus(TaskStatus.IN_PROGRESS);

            when(taskRepo.findById(1L)).thenReturn(Optional.of(task));
            when(taskRepo.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

            Task result = taskService.complete(1L);

            assertEquals(TaskStatus.FINISHED, result.getStatus());
            assertNotNull(result.getEndAt());
        }
    }

    @Nested
    @DisplayName("Reopen Task")
    class ReopenTaskTests {

        @Test
        @DisplayName("Should set ASSIGNED status if assignee exists")
        void reopen_shouldSetAssigned() {
            setId(task, 1L);
            task.setStatus(TaskStatus.FINISHED);
            task.setAssignedTo(processor);

            when(taskRepo.findById(1L)).thenReturn(Optional.of(task));
            when(taskRepo.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

            Task result = taskService.reopen(1L);

            assertEquals(TaskStatus.ASSIGNED, result.getStatus());
            assertNull(result.getEndAt());
        }

        @Test
        @DisplayName("Should set NEW status if no assignee")
        void reopen_shouldSetNewIfNoAssignee() {
            setId(task, 1L);
            task.setStatus(TaskStatus.FINISHED);
            task.setAssignedTo(null);

            when(taskRepo.findById(1L)).thenReturn(Optional.of(task));
            when(taskRepo.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

            Task result = taskService.reopen(1L);

            assertEquals(TaskStatus.NEW, result.getStatus());
        }
    }

    @Nested
    @DisplayName("Unassign Task")
    class UnassignTaskTests {

        @Test
        @DisplayName("Should remove assignee and set NEW")
        void unassign_shouldRemoveAssignee() {
            setId(task, 1L);
            task.setAssignedTo(processor);
            task.setStatus(TaskStatus.ASSIGNED);

            when(taskRepo.findById(1L)).thenReturn(Optional.of(task));
            when(taskRepo.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

            Task result = taskService.unassign(1L);

            assertNull(result.getAssignedTo());
            assertEquals(TaskStatus.NEW, result.getStatus());
            assertNull(result.getAssignedAt());
        }
    }

    @Nested
    @DisplayName("Delete Task")
    class DeleteTaskTests {

        @Test
        @DisplayName("Should delete NEW task")
        void delete_shouldDeleteNewTask() {
            setId(task, 1L);
            task.setStatus(TaskStatus.NEW);

            when(taskRepo.findById(1L)).thenReturn(Optional.of(task));

            taskService.delete(1L);

            verify(taskRepo).delete(task);
        }

        @Test
        @DisplayName("Should delete ASSIGNED task")
        void delete_shouldDeleteAssignedTask() {
            setId(task, 1L);
            task.setStatus(TaskStatus.ASSIGNED);

            when(taskRepo.findById(1L)).thenReturn(Optional.of(task));

            taskService.delete(1L);

            verify(taskRepo).delete(task);
        }

        @Test
        @DisplayName("Should NOT delete IN_PROGRESS task")
        void delete_shouldThrowForInProgress() {
            setId(task, 1L);
            task.setStatus(TaskStatus.IN_PROGRESS);

            when(taskRepo.findById(1L)).thenReturn(Optional.of(task));

            RuntimeException ex = assertThrows(RuntimeException.class, () -> taskService.delete(1L));
            assertEquals("Cannot delete a task that is in progress or completed", ex.getMessage());
            verify(taskRepo, never()).delete(any());
        }

        @Test
        @DisplayName("Should NOT delete FINISHED task")
        void delete_shouldThrowForFinished() {
            setId(task, 1L);
            task.setStatus(TaskStatus.FINISHED);

            when(taskRepo.findById(1L)).thenReturn(Optional.of(task));

            RuntimeException ex = assertThrows(RuntimeException.class, () -> taskService.delete(1L));
            assertEquals("Cannot delete a task that is in progress or completed", ex.getMessage());
            verify(taskRepo, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("Query Tasks")
    class QueryTaskTests {

        @Test
        @DisplayName("Should return all tasks")
        void getAll_shouldReturnAllTasks() {
            when(taskRepo.findAll()).thenReturn(List.of(task));

            List<Task> result = taskService.getAll();

            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Should return task count")
        void count_shouldReturnCount() {
            when(taskRepo.count()).thenReturn(5L);

            assertEquals(5L, taskService.count());
        }

        @Test
        @DisplayName("Should count by status")
        void countByStatus_shouldFilter() {
            when(taskRepo.countByStatus(TaskStatus.ASSIGNED)).thenReturn(3L);

            assertEquals(3L, taskService.countByStatus(TaskStatus.ASSIGNED));
        }
    }
}
