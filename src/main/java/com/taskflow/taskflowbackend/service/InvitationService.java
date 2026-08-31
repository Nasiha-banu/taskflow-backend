package com.taskflow.taskflowbackend.service;

import com.taskflow.taskflowbackend.entity.EmailVerificationToken;
import com.taskflow.taskflowbackend.entity.InvitationToken;
import com.taskflow.taskflowbackend.entity.Role;
import com.taskflow.taskflowbackend.entity.User;
import com.taskflow.taskflowbackend.entity.Workspace;
import com.taskflow.taskflowbackend.repository.EmailVerificationTokenRepository;
import com.taskflow.taskflowbackend.repository.InvitationTokenRepository;
import com.taskflow.taskflowbackend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class InvitationService {

    private final InvitationTokenRepository invitationTokenRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    public InvitationService(
            InvitationTokenRepository invitationTokenRepository,
            EmailVerificationTokenRepository emailVerificationTokenRepository,
            UserRepository userRepository,
            EmailService emailService,
            PasswordEncoder passwordEncoder) {

        this.invitationTokenRepository =
                invitationTokenRepository;

        this.emailVerificationTokenRepository =
                emailVerificationTokenRepository;

        this.userRepository =
                userRepository;

        this.emailService =
                emailService;

        this.passwordEncoder =
                passwordEncoder;
    }

    // =========================================================
    // ADMIN INVITES MEMBER
    // =========================================================

    @Transactional
    public void inviteMember(
            String email,
            User admin) {

        if (admin == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Admin authentication is required"
            );
        }

        // Only ADMIN can invite
        if (admin.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only ADMIN can invite members"
            );
        }

        if (admin.getWorkspace() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Admin is not associated with a workspace"
            );
        }

        // Normalize email
        if (email == null ||
                email.trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Member email is required"
            );
        }

        String normalizedEmail =
                email.trim().toLowerCase();

        // Check whether account already exists
        if (userRepository
                .findByEmail(normalizedEmail)
                .isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists"
            );
        }

        // Remove any old invitation
        invitationTokenRepository.deleteByEmail(
                normalizedEmail
        );

        // Generate secure invitation token
        String token =
                UUID.randomUUID().toString();

        InvitationToken invitation =
                new InvitationToken();

        invitation.setToken(token);
        invitation.setEmail(normalizedEmail);
        invitation.setInvitedBy(admin);

        // Invitation valid for 24 hours
        invitation.setExpiryDate(
                LocalDateTime.now().plusHours(24)
        );

        invitation.setUsed(false);

        invitationTokenRepository.save(
                invitation
        );

        // Send invitation email
        try {

            emailService.sendInvitationEmail(
                    normalizedEmail,
                    admin.getName(),
                    token
            );

        } catch (Exception e) {

            System.err.println(
                    "Invitation was created, but invitation email could not be sent."
            );

            e.printStackTrace();

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Invitation was created, but the email could not be sent"
            );
        }
    }

    // =========================================================
    // VALIDATE INVITATION
    // =========================================================

    public InvitationToken validateInvitation(
            String token) {

        if (token == null ||
                token.trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invitation token is required"
            );
        }

        InvitationToken invitation =
                invitationTokenRepository
                        .findByToken(token)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Invalid invitation link"
                                )
                        );

        // Already used
        if (invitation.isUsed()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This invitation has already been used"
            );
        }

        // Expired
        if (invitation.getExpiryDate()
                .isBefore(LocalDateTime.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This invitation has expired"
            );
        }

        return invitation;
    }

    // =========================================================
    // REGISTER MEMBER THROUGH INVITATION
    // =========================================================

    @Transactional
    public User registerMember(
            String token,
            String name,
            String password) {

        // Validate invitation
        InvitationToken invitation =
                validateInvitation(token);

        // Validate name
        if (name == null ||
                name.trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Name is required"
            );
        }

        // Validate password
        if (password == null ||
                password.length() < 8) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must contain at least 8 characters"
            );
        }

        String invitedEmail =
                invitation.getEmail()
                        .trim()
                        .toLowerCase();

        // Make sure account doesn't already exist
        if (userRepository
                .findByEmail(invitedEmail)
                .isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account with this email already exists"
            );
        }

        // =====================================================
        // GET ADMIN WORKSPACE
        // =====================================================

        User admin =
                invitation.getInvitedBy();

        if (admin == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invitation has no associated admin"
            );
        }

        Workspace workspace =
                admin.getWorkspace();

        if (workspace == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invited admin has no workspace"
            );
        }

        // =====================================================
        // CREATE MEMBER
        // =====================================================

        User member =
                new User();

        member.setName(
                name.trim()
        );

        member.setEmail(
                invitedEmail
        );

        member.setPassword(
                passwordEncoder.encode(password)
        );

        // Invitation registration always creates MEMBER
        member.setRole(Role.MEMBER);

        // Email must be verified
        member.setEmailVerified(false);

        // Put member into Admin's workspace
        member.setWorkspace(workspace);

        User savedMember =
                userRepository.save(member);

        // =====================================================
        // MARK INVITATION USED
        // =====================================================

        invitation.setUsed(true);

        invitationTokenRepository.save(
                invitation
        );

        // =====================================================
        // CREATE EMAIL VERIFICATION TOKEN
        // =====================================================

        emailVerificationTokenRepository.deleteByUserId(
                savedMember.getId()
        );

        String verificationToken =
                UUID.randomUUID().toString();

        EmailVerificationToken emailToken =
                new EmailVerificationToken();

        emailToken.setToken(
                verificationToken
        );

        emailToken.setUser(
                savedMember
        );

        // Valid for 24 hours
        emailToken.setExpiryDate(
                LocalDateTime.now().plusHours(24)
        );

        emailVerificationTokenRepository.save(
                emailToken
        );

        // =====================================================
        // SEND VERIFICATION EMAIL
        // =====================================================

        try {

            emailService.sendVerificationEmail(
                    savedMember.getEmail(),
                    savedMember.getName(),
                    verificationToken
            );

        } catch (Exception e) {

            System.err.println(
                    "Member was created, but verification email could not be sent."
            );

            e.printStackTrace();

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Member was created, but verification email could not be sent"
            );
        }

        return savedMember;
    }
}