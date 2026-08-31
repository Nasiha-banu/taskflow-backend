package com.taskflow.taskflowbackend.dto;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        UserSummaryResponse admin,
        Long workspaceId,
        String workspaceName
) {
}