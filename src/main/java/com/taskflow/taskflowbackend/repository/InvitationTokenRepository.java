package com.taskflow.taskflowbackend.repository;

import com.taskflow.taskflowbackend.entity.InvitationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvitationTokenRepository
        extends JpaRepository<InvitationToken, Long> {

    // Find invitation using the token from the email link
    Optional<InvitationToken> findByToken(String token);

    // Find all invitations sent to an email
    List<InvitationToken> findByEmail(String email);

    // Remove existing invitations for an email
    void deleteByEmail(String email);
}