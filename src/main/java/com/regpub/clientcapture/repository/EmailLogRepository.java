package com.regpub.clientcapture.repository;

import com.regpub.clientcapture.entity.EmailLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {
    List<EmailLog> findByFromUser_IdOrderBySentAtDesc(Long userId);
}

