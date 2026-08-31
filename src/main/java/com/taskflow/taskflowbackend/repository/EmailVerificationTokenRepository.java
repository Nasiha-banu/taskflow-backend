package com.taskflow.taskflowbackend.repository;

import com.taskflow.taskflowbackend.entity.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailVerificationTokenRepository
        extends JpaRepository<EmailVerificationToken, Long> {

    // Find verification token from email link
    Optional<EmailVerificationToken> findByToken(String token);

    // Remove existing verification token for a user
    void deleteByUserId(Long userId);
}