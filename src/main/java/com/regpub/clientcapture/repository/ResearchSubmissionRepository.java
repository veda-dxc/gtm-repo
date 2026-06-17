
package com.regpub.clientcapture.repository;

import com.regpub.clientcapture.entity.ResearchSubmission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResearchSubmissionRepository extends JpaRepository<ResearchSubmission, Long> {

    boolean existsByTaskId(Long taskId);

    boolean existsByBusinessKey(String businessKey);

    Page<ResearchSubmission> findAllByOrderByIdDesc(Pageable pageable);

    Page<ResearchSubmission> findByTask_CountryIgnoreCase(String country, Pageable pageable);

    Page<ResearchSubmission> findByTask_ConditionIgnoreCase(String condition, Pageable pageable);

    Page<ResearchSubmission> findByTask_AssignedTo_Id(Long processorId, Pageable pageable);

    long countByTask_CountryIgnoreCase(String country);
}
