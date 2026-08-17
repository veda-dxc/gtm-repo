package com.regpub.clientcapture.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "research_contacts")
public class ResearchContact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "designation")
    private String designation;

    @Column(name = "contact_name")
    private String contactName;

    @Column(name = "email_id")
    private String emailId;

    @Column(name = "phone_no")
    private String phoneNo;

    @Column(name = "linked_in_id", length = 500)
    private String linkedInId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "research_entry_id", nullable = false)
    @JsonIgnore
    private ResearchEntry researchEntry;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }

    public String getEmailId() { return emailId; }
    public void setEmailId(String emailId) { this.emailId = emailId; }

    public String getPhoneNo() { return phoneNo; }
    public void setPhoneNo(String phoneNo) { this.phoneNo = phoneNo; }

    public String getLinkedInId() { return linkedInId; }
    public void setLinkedInId(String linkedInId) { this.linkedInId = linkedInId; }

    public ResearchEntry getResearchEntry() { return researchEntry; }
    public void setResearchEntry(ResearchEntry researchEntry) { this.researchEntry = researchEntry; }
}
