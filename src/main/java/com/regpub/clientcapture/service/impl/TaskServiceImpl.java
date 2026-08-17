
package com.regpub.clientcapture.service.impl;

import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.enums.TaskStatus;
import com.regpub.clientcapture.repository.TaskRepository;
import com.regpub.clientcapture.repository.UserRepository;
import com.regpub.clientcapture.service.TaskService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskServiceImpl implements TaskService {
    private final TaskRepository taskRepo;
    private final UserRepository userRepo;

    public TaskServiceImpl(TaskRepository t, UserRepository u) {
        this.taskRepo = t;
        this.userRepo = u;
    }

    public Task create(Task t) {
        t.setStatus(TaskStatus.NEW);
        return taskRepo.save(t);
    }

    public Task assign(Long taskId, Long userId) {
        Task task = taskRepo.findById(taskId).orElseThrow();
        User u = userRepo.findById(userId).orElseThrow();

        if (!"PROCESSOR".equalsIgnoreCase(u.getRole())) {
            throw new RuntimeException("Only processor allowed");
        }

        task.setAssignedTo(u);
        task.setStatus(TaskStatus.ASSIGNED);
        task.setAssignedAt(java.time.LocalDateTime.now());
        task.setModifiedAt(java.time.LocalDateTime.now());
        task.setEndAt(null);
        return taskRepo.save(task);
    }

    public Task start(Long taskId, Long userId) {
        Task t = taskRepo.findById(taskId).orElseThrow();
        if (t.getAssignedTo() == null || !t.getAssignedTo().getId().equals(userId))
            throw new RuntimeException("Not assigned");
        t.setStatus(TaskStatus.IN_PROGRESS);
        t.setModifiedAt(java.time.LocalDateTime.now());
        return taskRepo.save(t);
    }

    @Override
    public Task complete(Long taskId) {
        Task t = taskRepo.findById(taskId).orElseThrow();
        // TaskStatus enum defines FINISHED (not COMPLETED) - use FINISHED
        t.setStatus(TaskStatus.FINISHED);
        t.setEndAt(java.time.LocalDateTime.now());
        t.setModifiedAt(java.time.LocalDateTime.now());
        return taskRepo.save(t);
    }

    @Override
    public Task reopen(Long taskId) {
        Task t = taskRepo.findById(taskId).orElseThrow();
        // If task is assigned, move back to ASSIGNED, otherwise NEW
        if (t.getAssignedTo() != null) {
            t.setStatus(TaskStatus.ASSIGNED);
        } else {
            t.setStatus(TaskStatus.NEW);
        }
        t.setEndAt(null);
        t.setModifiedAt(java.time.LocalDateTime.now());
        return taskRepo.save(t);
    }

    @Override
    public Task unassign(Long taskId) {
        Task t = taskRepo.findById(taskId).orElseThrow();
        t.setAssignedTo(null);
        t.setStatus(TaskStatus.NEW);
        t.setModifiedAt(java.time.LocalDateTime.now());
        t.setAssignedAt(null);
        return taskRepo.save(t);
    }

    @Override
    public void delete(Long taskId) {
        Task t = taskRepo.findById(taskId).orElseThrow();
        if (t.getStatus() == TaskStatus.IN_PROGRESS || t.getStatus() == TaskStatus.FINISHED) {
            throw new RuntimeException("Cannot delete a task that is in progress or completed");
        }
        taskRepo.delete(t);
    }

    public List<Task> all() {
        return taskRepo.findAll();
    }

    @Override
    public List<Task> getAll() {
        return taskRepo.findAll();
    }


    @Override
    public long count() {
        return taskRepo.count();
    }

    @Override
    public long countByStatus(TaskStatus status) {
        return taskRepo.countByStatus(status);
    }



    @Override
    public List<Task> findByAssignedUserEmail(String email) {
        return taskRepo.findByAssignedTo_EmailIgnoreCaseAndStatusNotOrderByIdDesc(email, TaskStatus.FINISHED);
    }

    @Override
    public List<Task> findAllActive() {
        return taskRepo.findByStatusNotOrderByIdDesc(TaskStatus.FINISHED);
    }



}
