package com.taskflow.taskflowbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProgressUpdateRequest {

    @NotBlank(message = "Progress update is required")
    @Size(
            max = 2000,
            message = "Progress update must be at most 2000 characters"
    )
    private String message;

    public ProgressUpdateRequest() {
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}