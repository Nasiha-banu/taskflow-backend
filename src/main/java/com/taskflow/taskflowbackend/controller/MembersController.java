package com.taskflow.taskflowbackend.controller;

import com.taskflow.taskflowbackend.entity.Role;
import com.taskflow.taskflowbackend.entity.User;
import com.taskflow.taskflowbackend.entity.Workspace;
import com.taskflow.taskflowbackend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MembersController {

    private final UserRepository userRepository;

    public MembersController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // =========================================================
    // GET MEMBERS OF CURRENT ADMIN'S WORKSPACE
    // =========================================================

    @GetMapping
    public List<MemberResponse> getMembers(
            Authentication authentication) {

        User admin = getLoggedInUser(authentication);

        // Only ADMIN can access this endpoint
        if (admin.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only ADMIN can view workspace members"
            );
        }

        Workspace workspace = admin.getWorkspace();

        if (workspace == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Admin is not associated with a workspace"
            );
        }

        return userRepository
                .findByWorkspaceIdAndRole(
                        workspace.getId(),
                        Role.MEMBER
                )
                .stream()
                .map(member -> new MemberResponse(
                        member.getId(),
                        member.getName(),
                        member.getEmail(),
                        member.isEmailVerified()
                ))
                .toList();
    }

    // =========================================================
    // GET LOGGED-IN USER
    // =========================================================

    private User getLoggedInUser(
            Authentication authentication) {

        if (authentication == null ||
                authentication.getName() == null ||
                authentication.getName().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        return userRepository.findByEmail(
                authentication.getName()
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                )
        );
    }

    // =========================================================
    // MEMBER RESPONSE
    // =========================================================

    public record MemberResponse(
            Long id,
            String name,
            String email,
            boolean emailVerified
    ) {
    }
}