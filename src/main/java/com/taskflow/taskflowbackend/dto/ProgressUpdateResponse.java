package com.taskflow.taskflowbackend.dto;

import java.time.LocalDateTime;

public record ProgressUpdateResponse(
        Long id,
        Long taskId,
        UserSummaryResponse user,
        String message,
        LocalDateTime createdAt
) {
}