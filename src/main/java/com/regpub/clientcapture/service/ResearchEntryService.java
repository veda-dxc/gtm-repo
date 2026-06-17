package com.regpub.clientcapture.service;

import com.regpub.clientcapture.entity.ResearchEntry;

import java.util.List;
import java.util.Optional;

public interface ResearchEntryService {
    ResearchEntry save(ResearchEntry e);
    List<ResearchEntry> findByTaskId(Long taskId);
    List<ResearchEntry> findByCreatorId(Long userId);
    Optional<ResearchEntry> findById(Long id);
    void delete(Long id);
    List<ResearchEntry> findAllOrderByCreatedAtDesc();
}



