package com.taskflow.taskflowbackend.controller;

import com.taskflow.taskflowbackend.dto.MemberInvitationRequest;
import com.taskflow.taskflowbackend.dto.MemberRegisterRequest;
import com.taskflow.taskflowbackend.entity.InvitationToken;
import com.taskflow.taskflowbackend.entity.User;
import com.taskflow.taskflowbackend.repository.UserRepository;
import com.taskflow.taskflowbackend.service.InvitationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/invitations")
public class InvitationController {

    private final InvitationService invitationService;
    private final UserRepository userRepository;

    public InvitationController(
            InvitationService invitationService,
            UserRepository userRepository) {

        this.invitationService = invitationService;
        this.userRepository = userRepository;
    }

    // =========================================================
    // ADMIN SENDS MEMBER INVITATION
    // =========================================================

    @PostMapping
    public String inviteMember(
            @Valid @RequestBody MemberInvitationRequest request,
            Authentication authentication) {

        if (authentication == null ||
                authentication.getName() == null ||
                authentication.getName().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        User admin = userRepository.findByEmail(
                authentication.getName()
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Admin not found"
                )
        );

        invitationService.inviteMember(
                request.getEmail(),
                admin
        );

        return "Invitation sent successfully.";
    }

    // =========================================================
    // VALIDATE INVITATION TOKEN
    // =========================================================

    @GetMapping("/{token}")
    public InvitationResponse validateInvitation(
            @PathVariable String token) {

        InvitationToken invitation =
                invitationService.validateInvitation(token);

        return new InvitationResponse(
                invitation.getEmail(),
                invitation.getInvitedBy().getName()
        );
    }

    // =========================================================
    // MEMBER REGISTERS THROUGH INVITATION
    // =========================================================

    @PostMapping("/register")
    public String registerMember(
            @Valid @RequestBody MemberRegisterRequest request) {

        User member = invitationService.registerMember(
                request.getToken(),
                request.getName(),
                request.getPassword()
        );

        return "Member account created successfully for "
                + member.getEmail()
                + ". Please check your email to verify your account.";
    }

    // =========================================================
    // INVITATION RESPONSE
    // =========================================================

    public record InvitationResponse(
            String email,
            String invitedBy
    ) {
    }
}