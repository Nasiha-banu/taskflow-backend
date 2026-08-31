package com.taskflow.taskflowbackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class MemberInvitationRequest {

    @NotBlank(message = "Member email is required")
    @Email(message = "Please enter a valid email address")
    private String email;

    public MemberInvitationRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}