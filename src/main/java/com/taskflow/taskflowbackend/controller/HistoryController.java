package com.taskflow.taskflowbackend.controller;

import com.taskflow.taskflowbackend.dto.HistoryResponse;
import com.taskflow.taskflowbackend.entity.Role;
import com.taskflow.taskflowbackend.entity.TaskHistory;
import com.taskflow.taskflowbackend.entity.User;
import com.taskflow.taskflowbackend.entity.Workspace;
import com.taskflow.taskflowbackend.repository.TaskHistoryRepository;
import com.taskflow.taskflowbackend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/history")
public class HistoryController {

    private final TaskHistoryRepository taskHistoryRepository;
    private final UserRepository userRepository;

    public HistoryController(
            TaskHistoryRepository taskHistoryRepository,
            UserRepository userRepository) {

        this.taskHistoryRepository =
                taskHistoryRepository;

        this.userRepository =
                userRepository;
    }

    // =========================================================
    // ADMIN HISTORY
    // =========================================================

    @GetMapping("/all")
    public List<HistoryResponse> getAllHistory(
            Authentication authentication) {

        User admin =
                getLoggedInUser(authentication);

        if (admin.getRole() != Role.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only ADMIN can view workspace history"
            );
        }

        Workspace workspace =
                getWorkspace(admin);

        return taskHistoryRepository
                .findByWorkspaceIdOrderByChangedAtDesc(
                        workspace.getId()
                )
                .stream()
                .map(HistoryController::toResponse)
                .toList();
    }

    // =========================================================
    // MEMBER HISTORY
    // =========================================================

    @GetMapping("/my-history")
    public List<HistoryResponse> getMyHistory(
            Authentication authentication) {

        User member =
                getLoggedInUser(authentication);

        Workspace workspace =
                getWorkspace(member);

        return taskHistoryRepository
                .findByWorkspaceIdAndPerformedByOrderByChangedAtDesc(
                        workspace.getId(),
                        member.getEmail()
                )
                .stream()
                .map(HistoryController::toResponse)
                .toList();
    }

    // =========================================================
    // GET USER
    // =========================================================

    private User getLoggedInUser(
            Authentication authentication) {

        if (authentication == null ||
                authentication.getName() == null) {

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
    // GET WORKSPACE
    // =========================================================

    private Workspace getWorkspace(
            User user) {

        if (user.getWorkspace() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User is not associated with a workspace"
            );
        }

        return user.getWorkspace();
    }

    // =========================================================
    // ENTITY -> DTO
    // =========================================================

    private static HistoryResponse toResponse(
            TaskHistory history) {

        return new HistoryResponse(
                history.getId(),
                history.getTaskId(),
                history.getTaskTitle(),
                history.getAction(),
                history.getOldStatus(),
                history.getNewStatus(),
                history.getOldDeadline(),
                history.getNewDeadline(),
                history.getPerformedBy(),
                history.getChangedAt()
        );
    }
}