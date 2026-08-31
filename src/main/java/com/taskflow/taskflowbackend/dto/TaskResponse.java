package com.taskflow.taskflowbackend.dto;

import com.taskflow.taskflowbackend.enums.TaskPriority;
import com.taskflow.taskflowbackend.enums.TaskStatus;

import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        LocalDateTime deadline,
        ProjectSummaryResponse project,
        UserSummaryResponse assignedUser,
        UserSummaryResponse assignedBy
) {
}