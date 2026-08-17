package com.regpub.clientcapture.service.impl;

import com.regpub.clientcapture.dto.report.ProcessorEntryExportRow;
import com.regpub.clientcapture.dto.report.ProcessorEntryReportResponse;
import com.regpub.clientcapture.entity.ResearchContact;
import com.regpub.clientcapture.entity.ResearchEntry;
import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.repository.ResearchEntryRepository;
import com.regpub.clientcapture.service.ResearchEntryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ResearchEntryServiceImpl implements ResearchEntryService {

    private final ResearchEntryRepository repo;

    public ResearchEntryServiceImpl(ResearchEntryRepository repo) {
        this.repo = repo;
    }

    @Override
    public ResearchEntry save(ResearchEntry e) {
        return repo.save(e);
    }

    @Override
    public List<ResearchEntry> findByTaskId(Long taskId) {
        return repo.findByTask_IdOrderByIdAsc(taskId);
    }

    @Override
    public List<ResearchEntry> findByCreatorId(Long userId) {
        return repo.findByCreatedBy_IdOrderByCreatedAtDesc(userId);
    }

    @Override
    public Optional<ResearchEntry> findById(Long id) {
        return repo.findById(id);
    }

    @Override
    public void delete(Long id) {
        repo.deleteById(id);
    }

    @Override
    public List<ResearchEntry> findAllOrderByCreatedAtDesc() {
        return repo.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public Page<ProcessorEntryReportResponse> getProcessorEntryReports(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? 10 : size;
        Pageable pageable = PageRequest.of(safePage, safeSize);

        Page<ResearchEntry> entries = repo.findByCreatedBy_RoleIgnoreCaseOrderByCreatedAtDesc("PROCESSOR", pageable);
        List<ProcessorEntryReportResponse> rows = new ArrayList<>();

        for (ResearchEntry entry : entries.getContent()) {
            rows.addAll(toProcessorEntryReportResponses(entry));
        }

        // Note: totalElements remains based on ResearchEntry count, while displayed rows may expand by contacts.
        return new PageImpl<>(rows, pageable, entries.getTotalElements());
    }

    @Override
    public List<ProcessorEntryReportResponse> getAllProcessorEntryReports() {
        List<ResearchEntry> entries = repo.findByCreatedBy_RoleIgnoreCaseOrderByCreatedAtDesc("PROCESSOR");
        List<ProcessorEntryReportResponse> rows = new ArrayList<>();
        for (ResearchEntry entry : entries) {
            rows.addAll(toProcessorEntryReportResponses(entry));
        }
        return rows;
    }

    @Override
    public List<ProcessorEntryExportRow> getProcessorEntryExportRows() {
        List<ProcessorEntryExportRow> rows = new ArrayList<>();
        List<ResearchEntry> entries = repo.findAllByOrderByCreatedAtDesc();

        for (ResearchEntry entry : entries) {
            if (entry.getContacts() != null && !entry.getContacts().isEmpty()) {
                for (ResearchContact contact : entry.getContacts()) {
                    rows.add(toProcessorEntryExportRow(entry, contact));
                }
            } else {
                rows.add(toProcessorEntryExportRow(entry, null));
            }
        }

        return rows;
    }

    private List<ProcessorEntryReportResponse> toProcessorEntryReportResponses(ResearchEntry entry) {
        List<ProcessorEntryReportResponse> rows = new ArrayList<>();

        if (entry.getContacts() != null && !entry.getContacts().isEmpty()) {
            for (ResearchContact contact : entry.getContacts()) {
                rows.add(toProcessorEntryReportResponse(entry, contact));
            }
        } else {
            rows.add(toProcessorEntryReportResponse(entry, null));
        }

        return rows;
    }

    private ProcessorEntryReportResponse toProcessorEntryReportResponse(ResearchEntry entry, ResearchContact contact) {
        ProcessorEntryReportResponse response = new ProcessorEntryReportResponse();
        populateCommonFields(response, entry);

        if (contact != null) {
            response.setContactDesignation(contact.getDesignation());
            response.setContactName(contact.getContactName());
            response.setEmail(contact.getEmailId());
            response.setPhone(contact.getPhoneNo());
            response.setLinkedIn(contact.getLinkedInId());
        } else {
            response.setContactDesignation("");
            response.setContactName("");
            response.setEmail(entry.getEmailId());
            response.setPhone(entry.getPhoneNo());
            response.setLinkedIn("");
        }

        return response;
    }

    private ProcessorEntryExportRow toProcessorEntryExportRow(ResearchEntry entry, ResearchContact contact) {
        ProcessorEntryExportRow row = new ProcessorEntryExportRow();

        row.setEntryId(entry.getId());
        row.setCompanyName(entry.getCompanyName());
        row.setCompanySize(entry.getCompanySize());
        row.setTherapeuticAreas(entry.getTherapeuticAreas());
        row.setKeyRegions(entry.getKeyRegions());
        row.setComments(entry.getComments());
        row.setRegOps(entry.getRegOps());
        row.setRegAffairs(entry.getRegAffairs());
        row.setItDigital(entry.getItDigital());
        row.setLateStage(entry.getLateStage());
        row.setFilingWindows(entry.getFilingWindows());
        row.setHealthAuthority(entry.getHealthAuthority());
        row.setEctdVersion(entry.getEctdVersion());
        row.setModernizationGoals(entry.getModernizationGoals());
        row.setExistingToolset(entry.getExistingToolset());
        row.setMa(entry.getMa());
        row.setLeanTeam(entry.getLeanTeam());
        row.setJobPostings(entry.getJobPostings());
        row.setCreatedAt(entry.getCreatedAt());

        if (entry.getTask() != null) {
            row.setTaskId(entry.getTask().getId());
            row.setTaskStatus(entry.getTask().getStatus() != null ? String.valueOf(entry.getTask().getStatus()) : "");
            row.setCountry(entry.getTask().getCountry());
            row.setState(entry.getTask().getState());
            row.setCondition(entry.getTask().getCondition());
            row.setAssignedAt(entry.getTask().getAssignedAt());
            row.setModifiedAt(entry.getTask().getModifiedAt());
            row.setCompletedAt(entry.getTask().getEndAt());

            LocalDateTime assignedAt = entry.getTask().getAssignedAt();
            LocalDateTime endAt = entry.getTask().getEndAt();
            if (assignedAt != null && endAt != null) {
                row.setTimeTaken(formatDuration(assignedAt, endAt));
            }
        }

        User processor = entry.getCreatedBy();
        if (processor != null) {
            row.setProcessorName(processor.getFullName());
            row.setProcessorEmail(processor.getEmail());
        }

        if (contact != null) {
            row.setContactDesignation(contact.getDesignation());
            row.setContactName(contact.getContactName());
            row.setEmail(contact.getEmailId());
            row.setPhone(contact.getPhoneNo());
            row.setLinkedIn(contact.getLinkedInId());
        } else {
            row.setContactDesignation("");
            row.setContactName("");
            row.setEmail(entry.getEmailId());
            row.setPhone(entry.getPhoneNo());
            row.setLinkedIn("");
        }

        return row;
    }

    private void populateCommonFields(ProcessorEntryReportResponse response, ResearchEntry entry) {
        response.setEntryId(entry.getId());
        response.setCompanyName(entry.getCompanyName());
        response.setCompanySize(entry.getCompanySize());
        response.setTherapeuticAreas(entry.getTherapeuticAreas());
        response.setKeyRegions(entry.getKeyRegions());
        response.setComments(entry.getComments());
        response.setRegOps(entry.getRegOps());
        response.setRegAffairs(entry.getRegAffairs());
        response.setItDigital(entry.getItDigital());
        response.setLateStage(entry.getLateStage());
        response.setFilingWindows(entry.getFilingWindows());
        response.setHealthAuthority(entry.getHealthAuthority());
        response.setEctdVersion(entry.getEctdVersion());
        response.setModernizationGoals(entry.getModernizationGoals());
        response.setExistingToolset(entry.getExistingToolset());
        response.setMa(entry.getMa());
        response.setLeanTeam(entry.getLeanTeam());
        response.setJobPostings(entry.getJobPostings());
        response.setCreatedAt(entry.getCreatedAt());

        if (entry.getTask() != null) {
            response.setTaskId(entry.getTask().getId());
            response.setTaskStatus(entry.getTask().getStatus() != null ? String.valueOf(entry.getTask().getStatus()) : "");
            response.setCountry(entry.getTask().getCountry());
            response.setState(entry.getTask().getState());
            response.setCondition(entry.getTask().getCondition());
            response.setAssignedAt(entry.getTask().getAssignedAt());
            response.setModifiedAt(entry.getTask().getModifiedAt());
            response.setEndAt(entry.getTask().getEndAt());

            LocalDateTime assignedAt = entry.getTask().getAssignedAt();
            LocalDateTime endAt = entry.getTask().getEndAt();
            if (assignedAt != null && endAt != null) {
                response.setTimeTaken(formatDuration(assignedAt, endAt));
            }
        }

        User processor = entry.getCreatedBy();
        if (processor != null) {
            response.setProcessorName(processor.getFullName());
            response.setProcessorEmail(processor.getEmail());
        }
    }

    private String formatDuration(LocalDateTime start, LocalDateTime end) {
        Duration d = Duration.between(start, end);
        long days = d.toDays();
        long hours = d.toHours() % 24;
        long minutes = d.toMinutes() % 60;
        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0) sb.append(hours).append("h ");
        if (minutes > 0 || sb.length() == 0) sb.append(minutes).append("m");
        return sb.toString().trim();
    }
}
