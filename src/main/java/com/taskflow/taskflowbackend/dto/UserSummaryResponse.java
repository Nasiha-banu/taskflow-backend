package com.taskflow.taskflowbackend.dto;

public record UserSummaryResponse(
        Long id,
        String name,
        String email
) {
}