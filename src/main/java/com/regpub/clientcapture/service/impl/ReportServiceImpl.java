
package com.regpub.clientcapture.service.impl;

import com.regpub.clientcapture.dto.report.ReportResponse;
import com.regpub.clientcapture.entity.ResearchSubmission;
import com.regpub.clientcapture.repository.ResearchSubmissionRepository;
import com.regpub.clientcapture.service.ReportService;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService {

    private final ResearchSubmissionRepository repo;

    public ReportServiceImpl(ResearchSubmissionRepository repo) {
        this.repo = repo;
    }

    @Override
    public Page<ReportResponse> getAllSubmissions(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repo.findAllByOrderByIdDesc(pageable).map(this::map);
    }

    @Override
    public Page<ReportResponse> getByCountry(String country, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repo.findByTask_CountryIgnoreCase(country, pageable).map(this::map);
    }

       @Override
    public Page<ReportResponse> getByCondition(String condition, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repo.findByTask_ConditionIgnoreCase(condition, pageable).map(this::map);
    }

          @Override
          public Page<ReportResponse> getByProcessor(Long processorId, int page, int size) {
              Pageable pageable = PageRequest.of(page, size);
              return repo.findByTask_AssignedTo_Id(processorId, pageable).map(this::map);
          }

    @Override
    public Map<String, Long> getSummary() {
        Map<String, Long> summary = new HashMap<>();
        summary.put("totalSubmissions", repo.count());
        summary.put("indiaCount", repo.countByTask_CountryIgnoreCase("India"));
        return summary;
    }

    private ReportResponse map(ResearchSubmission s) {
        ReportResponse r = new ReportResponse();
        r.setTaskId(s.getTask().getId());
        r.setCountry(s.getTask().getCountry());
        r.setState(s.getTask().getState());
        r.setCondition(s.getTask().getCondition());
        r.setContactName(s.getContactName());
        r.setEmail(s.getEmail());
        r.setCompanyName(s.getCompanyName());
        r.setDesignation(s.getDesignation());

        // map timestamps and compute time taken
        r.setModifiedAt(s.getTask().getModifiedAt());
        r.setEndAt(s.getTask().getEndAt());

        java.time.LocalDateTime assigned = s.getTask().getAssignedAt();
        java.time.LocalDateTime ended = s.getTask().getEndAt();
        String timeTaken = "";
        if (assigned != null && ended != null) {
            java.time.Duration dur = java.time.Duration.between(assigned, ended);
            long days = dur.toDays();
            long hours = dur.toHours() % 24;
            long minutes = dur.toMinutes() % 60;
            if (days > 0) timeTaken = days + "d " + hours + "h " + minutes + "m";
            else if (hours > 0) timeTaken = hours + "h " + minutes + "m";
            else timeTaken = minutes + "m";
        }
        r.setTimeTaken(timeTaken);

        return r;
    }
}
