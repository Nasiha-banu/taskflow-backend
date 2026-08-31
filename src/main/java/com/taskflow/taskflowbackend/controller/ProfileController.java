package com.taskflow.taskflowbackend.controller;

import com.taskflow.taskflowbackend.entity.User;
import com.taskflow.taskflowbackend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final UserRepository userRepository;

    public ProfileController(
            UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    // =========================================================
    // GET CURRENT USER PROFILE
    // =========================================================

    @GetMapping("/me")
    public ProfileResponse getMyProfile(
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        String workspaceName = null;
        String workspaceKey = null;

        if (user.getWorkspace() != null) {
            workspaceName =
                    user.getWorkspace().getName();

            workspaceKey =
                    user.getWorkspace().getWorkspaceKey();
        }

        return new ProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                user.isEmailVerified(),
                workspaceName,
                workspaceKey
        );
    }

    // =========================================================
    // UPDATE CURRENT USER PROFILE
    // =========================================================

    @PutMapping("/me")
    public ProfileResponse updateMyProfile(
            @RequestBody ProfileUpdateRequest request,
            Authentication authentication) {

        User user = getLoggedInUser(authentication);

        if (request == null ||
                request.name() == null ||
                request.name().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Name is required"
            );
        }

        String name = request.name().trim();

        if (name.length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Name must be at most 100 characters"
            );
        }

        // Only the name can be edited here.
        // Email, password, role and workspace are protected.
        user.setName(name);

        User savedUser =
                userRepository.save(user);

        String workspaceName = null;
        String workspaceKey = null;

        if (savedUser.getWorkspace() != null) {
            workspaceName =
                    savedUser.getWorkspace().getName();

            workspaceKey =
                    savedUser.getWorkspace().getWorkspaceKey();
        }

        return new ProfileResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                savedUser.isEmailVerified(),
                workspaceName,
                workspaceKey
        );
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
    // PROFILE UPDATE REQUEST
    // =========================================================

    public record ProfileUpdateRequest(
            String name
    ) {
    }

    // =========================================================
    // PROFILE RESPONSE
    // =========================================================

    public record ProfileResponse(
            Long id,
            String name,
            String email,
            String role,
            boolean emailVerified,
            String workspaceName,
            String workspaceKey
    ) {
    }
}