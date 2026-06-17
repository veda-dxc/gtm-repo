package com.regpub.clientcapture.repository;

import com.regpub.clientcapture.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByEmailIgnoreCaseAndToken(String email, String token);

    List<PasswordResetToken> findByEmailIgnoreCaseAndUsedFalse(String email);
}


