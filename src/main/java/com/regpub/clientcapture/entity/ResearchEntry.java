package com.regpub.clientcapture.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "research_entries")
public class ResearchEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "task_id")
    private Task task;

    private String companyName;
    private String companySize;
    private String therapeuticAreas;

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    @Column(name = "comments", columnDefinition = "NVARCHAR(MAX)")
    private String comments;

    private String keyRegions;
    // Legacy columns kept temporarily for backward compatibility with existing data/reports.
    private String emailId;
    private String phoneNo;

    @OneToMany(mappedBy = "researchEntry", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ResearchContact> contacts;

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

    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne
    private User createdBy;
    // getters and setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Task getTask() { return task; }
    public void setTask(Task task) { this.task = task; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanySize() { return companySize; }
    public void setCompanySize(String companySize) { this.companySize = companySize; }

    public String getTherapeuticAreas() { return therapeuticAreas; }
    public void setTherapeuticAreas(String therapeuticAreas) { this.therapeuticAreas = therapeuticAreas; }

    public String getKeyRegions() { return keyRegions; }
    public void setKeyRegions(String keyRegions) { this.keyRegions = keyRegions; }

    public String getEmailId() { return emailId; }
    public void setEmailId(String emailId) { this.emailId = emailId; }

    public String getPhoneNo() { return phoneNo; }
    public void setPhoneNo(String phoneNo) { this.phoneNo = phoneNo; }

    public List<ResearchContact> getContacts() { return contacts; }
    public void setContacts(List<ResearchContact> contacts) {
        replaceContacts(contacts);
    }

    public void replaceContacts(List<ResearchContact> newContacts) {
        List<ResearchContact> copy = newContacts == null ? new ArrayList<>() : new ArrayList<>(newContacts);
        if (this.contacts == null) {
            this.contacts = new ArrayList<>();
        }
        this.contacts.clear();

        for (ResearchContact contact : copy) {
            if (contact == null || isBlankContact(contact)) {
                continue;
            }
            contact.setResearchEntry(this);
            this.contacts.add(contact);
        }
    }

    public void syncLegacyContactFields() {
        if (this.contacts != null && !this.contacts.isEmpty()) {
            ResearchContact first = this.contacts.get(0);
            this.emailId = first.getEmailId();
            this.phoneNo = first.getPhoneNo();
        } else {
            this.emailId = null;
            this.phoneNo = null;
        }
    }

    private boolean isBlankContact(ResearchContact contact) {
        return isBlank(contact.getDesignation())
                && isBlank(contact.getContactName())
                && isBlank(contact.getEmailId())
                && isBlank(contact.getPhoneNo())
                && isBlank(contact.getLinkedInId());
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

}
