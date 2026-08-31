package com.taskflow.taskflowbackend.controller;

import com.taskflow.taskflowbackend.dto.ProgressUpdateRequest;
import com.taskflow.taskflowbackend.dto.ProgressUpdateResponse;
import com.taskflow.taskflowbackend.dto.UserSummaryResponse;
import com.taskflow.taskflowbackend.entity.ProgressUpdate;
import com.taskflow.taskflowbackend.service.ProgressUpdateService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class ProgressUpdateController {

    private final ProgressUpdateService progressUpdateService;

    public ProgressUpdateController(
            ProgressUpdateService progressUpdateService) {

        this.progressUpdateService =
                progressUpdateService;
    }

    // =========================================================
    // ADD PROGRESS UPDATE
    // =========================================================

    @PostMapping("/{taskId}/updates")
    public ProgressUpdateResponse addProgressUpdate(
            @PathVariable Long taskId,
            @Valid @RequestBody ProgressUpdateRequest request,
            Authentication authentication) {

        ProgressUpdate update =
                progressUpdateService.addProgressUpdate(
                        taskId,
                        request,
                        authentication.getName()
                );

        return toResponse(update);
    }

    // =========================================================
    // GET TASK PROGRESS UPDATES
    // =========================================================

    @GetMapping("/{taskId}/updates")
    public List<ProgressUpdateResponse> getTaskUpdates(
            @PathVariable Long taskId,
            Authentication authentication) {

        return progressUpdateService
                .getTaskUpdates(
                        taskId,
                        authentication.getName()
                )
                .stream()
                .map(
                        ProgressUpdateController::toResponse
                )
                .toList();
    }

    // =========================================================
    // ENTITY -> DTO
    // =========================================================

    private static ProgressUpdateResponse toResponse(
            ProgressUpdate update) {

        UserSummaryResponse user =
                new UserSummaryResponse(
                        update.getUser().getId(),
                        update.getUser().getName(),
                        update.getUser().getEmail()
                );

        return new ProgressUpdateResponse(
                update.getId(),
                update.getTask().getId(),
                user,
                update.getMessage(),
                update.getCreatedAt()
        );
    }
}