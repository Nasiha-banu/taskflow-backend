package com.taskflow.taskflowbackend.controller;

import com.taskflow.taskflowbackend.dto.AdminRegisterRequest;
import com.taskflow.taskflowbackend.dto.ForgotPasswordRequest;
import com.taskflow.taskflowbackend.dto.LoginRequest;
import com.taskflow.taskflowbackend.dto.LoginResponse;
import com.taskflow.taskflowbackend.dto.ResetPasswordRequest;
import com.taskflow.taskflowbackend.service.UserService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(
            UserService userService) {

        this.userService = userService;
    }

    // =========================================================
    // ADMIN / WORKSPACE REGISTRATION
    // =========================================================

    @PostMapping("/admin/register")
    public String registerAdmin(
            @Valid @RequestBody AdminRegisterRequest request) {

        userService.registerAdmin(request);

        return "Admin account created successfully. " +
                "Please check your email to verify your account.";
    }

    // =========================================================
    // LOGIN
    // =========================================================

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest loginRequest) {

        return userService.login(loginRequest);
    }

    // =========================================================
    // EMAIL VERIFICATION
    // =========================================================

    @GetMapping("/verify-email")
    public String verifyEmail(
            @RequestParam String token) {

        userService.verifyEmail(token);

        return "Email verified successfully. You can now log in.";
    }

    // =========================================================
    // FORGOT PASSWORD
    // =========================================================

    @PostMapping("/forgot-password")
    public String forgotPassword(
            @RequestBody ForgotPasswordRequest request) {

        userService.forgotPassword(request);

        return "Password reset email sent.";
    }

    // =========================================================
    // RESET PASSWORD
    // =========================================================

    @PostMapping("/reset-password")
    public String resetPassword(
            @RequestBody ResetPasswordRequest request) {

        userService.resetPassword(request);

        return "Password reset successfully.";
    }
}