package com.regpub.clientcapture.dto.report;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ProcessorEntryReportResponse {

    private Long entryId;
    private Long taskId;
    private String taskStatus;
    private String country;
    private String state;
    private String condition;
    private LocalDateTime assignedAt;
    private LocalDateTime modifiedAt;
    private LocalDateTime endAt;
    private String timeTaken;

    private String companyName;
    private String companySize;
    private String therapeuticAreas;
    private String keyRegions;
    private String comments;
    private String regOps;
    private String regAffairs;
    private String itDigital;
    private String lateStage;
    private String filingWindows;
    private String healthAuthority;
    private String ectdVersion;
    private String modernizationGoals;
    private String existingToolset;
    private String ma;
    private String leanTeam;
    private String jobPostings;
    private String processorName;
    private String processorEmail;
    private LocalDateTime createdAt;

    // New flattened contact columns for display/export: one row per contact.
    private String contactDesignation;
    private String contactName;
    private String email;
    private String phone;
    private String linkedIn;

    // Kept for backward compatibility. Do not use for new display/export.
    private List<String> contacts = new ArrayList<>();

    public Long getEntryId() { return entryId; }
    public void setEntryId(Long entryId) { this.entryId = entryId; }

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }

    public String getTaskStatus() { return taskStatus; }
    public void setTaskStatus(String taskStatus) { this.taskStatus = taskStatus; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public LocalDateTime getAssignedAt() { return assignedAt; }
    public void setAssignedAt(LocalDateTime assignedAt) { this.assignedAt = assignedAt; }

    public LocalDateTime getModifiedAt() { return modifiedAt; }
    public void setModifiedAt(LocalDateTime modifiedAt) { this.modifiedAt = modifiedAt; }

    public LocalDateTime getEndAt() { return endAt; }
    public void setEndAt(LocalDateTime endAt) { this.endAt = endAt; }

    public String getTimeTaken() { return timeTaken; }
    public void setTimeTaken(String timeTaken) { this.timeTaken = timeTaken; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanySize() { return companySize; }
    public void setCompanySize(String companySize) { this.companySize = companySize; }

    public String getTherapeuticAreas() { return therapeuticAreas; }
    public void setTherapeuticAreas(String therapeuticAreas) { this.therapeuticAreas = therapeuticAreas; }

    public String getKeyRegions() { return keyRegions; }
    public void setKeyRegions(String keyRegions) { this.keyRegions = keyRegions; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public String getRegOps() { return regOps; }
    public void setRegOps(String regOps) { this.regOps = regOps; }

    public String getRegAffairs() { return regAffairs; }
    public void setRegAffairs(String regAffairs) { this.regAffairs = regAffairs; }

    public String getItDigital() { return itDigital; }
    public void setItDigital(String itDigital) { this.itDigital = itDigital; }

    public String getLateStage() { return lateStage; }
    public void setLateStage(String lateStage) { this.lateStage = lateStage; }

    public String getFilingWindows() { return filingWindows; }
    public void setFilingWindows(String filingWindows) { this.filingWindows = filingWindows; }

    public String getHealthAuthority() { return healthAuthority; }
    public void setHealthAuthority(String healthAuthority) { this.healthAuthority = healthAuthority; }

    public String getEctdVersion() { return ectdVersion; }
    public void setEctdVersion(String ectdVersion) { this.ectdVersion = ectdVersion; }

    public String getModernizationGoals() { return modernizationGoals; }
    public void setModernizationGoals(String modernizationGoals) { this.modernizationGoals = modernizationGoals; }

    public String getExistingToolset() { return existingToolset; }
    public void setExistingToolset(String existingToolset) { this.existingToolset = existingToolset; }

    public String getMa() { return ma; }
    public void setMa(String ma) { this.ma = ma; }

    public String getLeanTeam() { return leanTeam; }
    public void setLeanTeam(String leanTeam) { this.leanTeam = leanTeam; }

    public String getJobPostings() { return jobPostings; }
    public void setJobPostings(String jobPostings) { this.jobPostings = jobPostings; }

    public String getProcessorName() { return processorName; }
    public void setProcessorName(String processorName) { this.processorName = processorName; }

    public String getProcessorEmail() { return processorEmail; }
    public void setProcessorEmail(String processorEmail) { this.processorEmail = processorEmail; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getContactDesignation() { return contactDesignation; }
    public void setContactDesignation(String contactDesignation) { this.contactDesignation = contactDesignation; }

    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getLinkedIn() { return linkedIn; }
    public void setLinkedIn(String linkedIn) { this.linkedIn = linkedIn; }

    public List<String> getContacts() { return contacts; }
    public void setContacts(List<String> contacts) { this.contacts = contacts; }
}
