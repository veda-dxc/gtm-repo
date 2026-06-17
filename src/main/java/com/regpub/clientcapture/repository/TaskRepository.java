
package com.regpub.clientcapture.repository;
import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task,Long>{
    long countByStatus(TaskStatus status);

    @Query("SELECT t FROM Task t WHERE t.assignedTo.email = :email")
    List<Task> findByAssignedUser(@Param("email") String email);
    List<Task> findByAssignedTo_EmailIgnoreCaseOrderByIdDesc(String email);
    List<Task> findByStatusNotOrderByIdDesc(TaskStatus status);
    List<Task> findByAssignedTo_EmailIgnoreCaseAndStatusNotOrderByIdDesc(String email, TaskStatus status);

    @Modifying
    @Query(value = "UPDATE tasks SET assigned_to_id = NULL, status = 'NEW', assigned_at = NULL, modified_at = NOW() WHERE assigned_to_id = :userId", nativeQuery = true)
    int clearAssignmentsByUserId(@Param("userId") Long userId);

}
