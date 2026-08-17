package com.regpub.clientcapture.repository;

import com.regpub.clientcapture.entity.ResearchEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ResearchEntryRepository extends JpaRepository<ResearchEntry, Long> {
    List<ResearchEntry> findByTask_IdOrderByIdAsc(Long taskId);
    List<ResearchEntry> findByCreatedBy_IdOrderByCreatedAtDesc(Long userId);

    @Modifying
    @Query(value = "UPDATE research_entries SET created_by_id = NULL WHERE created_by_id = :userId", nativeQuery = true)
    int clearCreatedByForUser(@Param("userId") Long userId);

    List<ResearchEntry> findAllByOrderByCreatedAtDesc();
    List<ResearchEntry> findByCreatedBy_RoleIgnoreCaseOrderByCreatedAtDesc(String role);
    Page<ResearchEntry> findByCreatedBy_RoleIgnoreCaseOrderByCreatedAtDesc(String role, Pageable pageable);
}
