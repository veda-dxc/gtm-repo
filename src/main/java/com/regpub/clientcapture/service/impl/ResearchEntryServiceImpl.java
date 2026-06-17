package com.regpub.clientcapture.service.impl;

import com.regpub.clientcapture.entity.ResearchEntry;
import com.regpub.clientcapture.repository.ResearchEntryRepository;
import com.regpub.clientcapture.service.ResearchEntryService;
import org.springframework.stereotype.Service;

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
}

