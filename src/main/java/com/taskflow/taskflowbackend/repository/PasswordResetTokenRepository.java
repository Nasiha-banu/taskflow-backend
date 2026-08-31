package com.taskflow.taskflowbackend.repository;

import com.taskflow.taskflowbackend.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    // Find reset token from the password reset link
    Optional<PasswordResetToken> findByToken(String token);

    // Remove previous reset tokens for a user
    void deleteByUserId(Long userId);
}