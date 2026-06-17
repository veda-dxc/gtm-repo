
package com.regpub.clientcapture.entity;

import jakarta.persistence.*;
import com.regpub.clientcapture.enums.TaskStatus;

@Entity
@Table(name = "tasks")
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    String country;
    String condition;
    @Enumerated(EnumType.STRING)
    TaskStatus status;
    private String state;

    // ✅ ADD THIS (critical)
    @ManyToOne
    private User assignedTo;

    private java.time.LocalDateTime assignedAt;
    private java.time.LocalDateTime modifiedAt;
    private java.time.LocalDateTime endAt;
    public Long getId() {
        return id;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String v) {
        this.country = v;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String v) {
        this.condition = v;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus s) {
        this.status = s;
    }

    // ✅ ADD THESE METHODS
    public User getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(User assignedTo) {
        this.assignedTo = assignedTo;
    }

    public java.time.LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(java.time.LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }

    public java.time.LocalDateTime getModifiedAt() {
        return modifiedAt;
    }

    public void setModifiedAt(java.time.LocalDateTime modifiedAt) {
        this.modifiedAt = modifiedAt;
    }

    public java.time.LocalDateTime getEndAt() {
        return endAt;
    }

    public void setEndAt(java.time.LocalDateTime endAt) {
        this.endAt = endAt;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

}
