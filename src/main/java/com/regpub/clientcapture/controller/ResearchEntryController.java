package com.regpub.clientcapture.controller;

import com.regpub.clientcapture.entity.ResearchEntry;
import com.regpub.clientcapture.entity.Task;
import com.regpub.clientcapture.repository.TaskRepository;
import com.regpub.clientcapture.service.ResearchEntryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tasks/{taskId}/entries")
public class ResearchEntryController {
    private final ResearchEntryService service;
    private final TaskRepository taskRepository;
    private final com.regpub.clientcapture.repository.UserRepository userRepository;

    public ResearchEntryController(ResearchEntryService service, TaskRepository taskRepository, com.regpub.clientcapture.repository.UserRepository userRepository) {
        this.service = service;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<ResearchEntry> list(@PathVariable Long taskId) {
        return service.findByTaskId(taskId);
    }

    @PostMapping
    public ResponseEntity<ResearchEntry> create(@PathVariable Long taskId, @RequestBody ResearchEntry entry, Authentication authentication) {
        Task t = taskRepository.findById(taskId).orElseThrow();
        entry.setTask(t);
        // set createdBy if authenticated
        if (authentication != null) {
            String email = authentication.getName();
            userRepository.findByEmailIgnoreCase(email).ifPresent(entry::setCreatedBy);
        }
        if (entry.getContacts() != null) {
            entry.replaceContacts(entry.getContacts());
            entry.syncLegacyContactFields();
        }
        ResearchEntry saved = service.save(entry);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{entryId}")
    public ResponseEntity<ResearchEntry> update(@PathVariable Long taskId, @PathVariable Long entryId, @RequestBody ResearchEntry entry) {
        Task t = taskRepository.findById(taskId).orElseThrow();
        Optional<ResearchEntry> existingOpt = service.findById(entryId);
        if (existingOpt.isEmpty() || !existingOpt.get().getTask().getId().equals(taskId)) {
            return ResponseEntity.notFound().build();
        }
        ResearchEntry existing = existingOpt.get();
        existing.setCompanyName(entry.getCompanyName());
        existing.setCompanySize(entry.getCompanySize());
        existing.setTherapeuticAreas(entry.getTherapeuticAreas());
        existing.setComments(entry.getComments());
        existing.setKeyRegions(entry.getKeyRegions());
        // Replace contacts only when the request contains contacts.
        // This preserves existing contacts for the current edit modal, which updates only core profile fields.
        if (entry.getContacts() != null) {
            existing.replaceContacts(entry.getContacts());
            existing.syncLegacyContactFields();
        }
        existing.setRegOps(entry.getRegOps());
        existing.setRegAffairs(entry.getRegAffairs());
        existing.setItDigital(entry.getItDigital());
        existing.setLateStage(entry.getLateStage());
        existing.setFilingWindows(entry.getFilingWindows());
        existing.setHealthAuthority(entry.getHealthAuthority());
        existing.setEctdVersion(entry.getEctdVersion());
        existing.setModernizationGoals(entry.getModernizationGoals());
        existing.setExistingToolset(entry.getExistingToolset());
        existing.setMa(entry.getMa());
        existing.setLeanTeam(entry.getLeanTeam());
        existing.setJobPostings(entry.getJobPostings());
        
        ResearchEntry updated = service.save(existing);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{entryId}")
    public ResponseEntity<?> delete(@PathVariable Long taskId, @PathVariable Long entryId) {
        Optional<ResearchEntry> existingOpt = service.findById(entryId);
        if (existingOpt.isEmpty() || !existingOpt.get().getTask().getId().equals(taskId)) {
            return ResponseEntity.notFound().build();
        }
        service.delete(entryId);
        return ResponseEntity.ok().build();
    }
}

