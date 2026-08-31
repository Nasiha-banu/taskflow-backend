package com.taskflow.taskflowbackend.dto;

import java.time.LocalDateTime;

public record HistoryResponse(
        Long id,
        Long taskId,
        String taskTitle,
        String action,
        String oldStatus,
        String newStatus,
        LocalDateTime oldDeadline,
        LocalDateTime newDeadline,
        String performedBy,
        LocalDateTime changedAt
) {
}