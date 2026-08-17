
package com.regpub.clientcapture.service;

import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.enums.TaskStatus;

import java.util.List;

public interface TaskService {
    List<Task> getAll();
    long count();
    long countByStatus(TaskStatus status);

    Task create(Task task);

    Task assign(Long taskId, Long userId);
    Task unassign(Long taskId);
    Task start(Long taskId, Long userId);
    Task complete(Long taskId);
    Task reopen(Long taskId);
    void delete(Long taskId);
    List<Task> findByAssignedUserEmail(String email);
    List<Task> findAllActive();
}
