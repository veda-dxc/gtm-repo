package com.regpub.clientcapture.dto.report;

import java.time.LocalDateTime;
import java.util.List;

public class ProcessorEntryReportResponse {
    private Long entryId;
    private Long taskId;
    private String companyName;
    private String companySize;
    private String therapeuticAreas;
    private String processorName;
    private String processorEmail;
    private String taskStatus;
    private LocalDateTime createdAt;
    private List<String> contacts;

    public Long getEntryId() { return entryId; }
    public void setEntryId(Long entryId) { this.entryId = entryId; }

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanySize() { return companySize; }
    public void setCompanySize(String companySize) { this.companySize = companySize; }

    public String getTherapeuticAreas() { return therapeuticAreas; }
    public void setTherapeuticAreas(String therapeuticAreas) { this.therapeuticAreas = therapeuticAreas; }

    public String getProcessorName() { return processorName; }
    public void setProcessorName(String processorName) { this.processorName = processorName; }

    public String getProcessorEmail() { return processorEmail; }
    public void setProcessorEmail(String processorEmail) { this.processorEmail = processorEmail; }

    public String getTaskStatus() { return taskStatus; }
    public void setTaskStatus(String taskStatus) { this.taskStatus = taskStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<String> getContacts() { return contacts; }
    public void setContacts(List<String> contacts) { this.contacts = contacts; }
}
