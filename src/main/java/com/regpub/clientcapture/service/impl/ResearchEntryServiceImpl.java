package com.regpub.clientcapture.service.impl;

import com.regpub.clientcapture.dto.report.ProcessorEntryReportResponse;
import com.regpub.clientcapture.entity.ResearchContact;
import com.regpub.clientcapture.entity.ResearchEntry;
import com.regpub.clientcapture.entity.User;
import com.regpub.clientcapture.repository.ResearchEntryRepository;
import com.regpub.clientcapture.service.ResearchEntryService;
import org.springframework.data.domain.Page;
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
//        int safeSize = size <= 0 ? 10 : Math.min(size, 100);
        int safeSize = size <= 0 ? 10 : size;
        // Repository method name already contains OrderByCreatedAtDesc.
        // Therefore the Pageable must not add another createdAt ordering.
        Pageable pageable = PageRequest.of(safePage, safeSize);

        return repo.findByCreatedBy_RoleIgnoreCaseOrderByCreatedAtDesc("PROCESSOR", pageable)
                .map(this::toProcessorEntryReportResponse);
    }

    private ProcessorEntryReportResponse toProcessorEntryReportResponse(ResearchEntry entry) {
        ProcessorEntryReportResponse response = new ProcessorEntryReportResponse();
        response.setEntryId(entry.getId());
        response.setCompanyName(entry.getCompanyName());
        response.setCompanySize(entry.getCompanySize());
        response.setTherapeuticAreas(entry.getTherapeuticAreas());
        response.setCreatedAt(entry.getCreatedAt());

        if (entry.getTask() != null) {
            response.setTaskId(entry.getTask().getId());
            response.setTaskStatus(entry.getTask().getStatus() != null ? String.valueOf(entry.getTask().getStatus()) : "");
            // New fields from Task
            response.setCountry(entry.getTask().getCountry());
            response.setState(entry.getTask().getState());
            response.setCondition(entry.getTask().getCondition());
            response.setModifiedAt(entry.getTask().getModifiedAt());
            response.setEndAt(entry.getTask().getEndAt());
            // compute time taken if possible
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

        List<String> contactDetails = new ArrayList<>();
        if (entry.getContacts() != null && !entry.getContacts().isEmpty()) {
            for (ResearchContact contact : entry.getContacts()) {
                List<String> parts = new ArrayList<>();
                if (hasText(contact.getContactName())) parts.add(contact.getContactName());
                if (hasText(contact.getEmailId())) parts.add(contact.getEmailId());
                if (hasText(contact.getPhoneNo())) parts.add(contact.getPhoneNo());
                if (hasText(contact.getLinkedInId())) parts.add(contact.getLinkedInId());
                if (!parts.isEmpty()) {
                    contactDetails.add(String.join(" | ", parts));
                }
            }
        } else {
            List<String> parts = new ArrayList<>();
            if (hasText(entry.getEmailId())) parts.add(entry.getEmailId());
            if (hasText(entry.getPhoneNo())) parts.add(entry.getPhoneNo());
            if (!parts.isEmpty()) {
                contactDetails.add(String.join(" | ", parts));
            }
        }
        response.setContacts(contactDetails);
        return response;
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

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
