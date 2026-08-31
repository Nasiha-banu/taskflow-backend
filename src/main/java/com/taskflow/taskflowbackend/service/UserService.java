package com.taskflow.taskflowbackend.service;

import com.taskflow.taskflowbackend.dto.AdminRegisterRequest;
import com.taskflow.taskflowbackend.dto.ForgotPasswordRequest;
import com.taskflow.taskflowbackend.dto.LoginRequest;
import com.taskflow.taskflowbackend.dto.LoginResponse;
import com.taskflow.taskflowbackend.dto.ResetPasswordRequest;
import com.taskflow.taskflowbackend.entity.EmailVerificationToken;
import com.taskflow.taskflowbackend.entity.PasswordResetToken;
import com.taskflow.taskflowbackend.entity.Role;
import com.taskflow.taskflowbackend.entity.User;
import com.taskflow.taskflowbackend.entity.Workspace;
import com.taskflow.taskflowbackend.repository.EmailVerificationTokenRepository;
import com.taskflow.taskflowbackend.repository.PasswordResetTokenRepository;
import com.taskflow.taskflowbackend.repository.UserRepository;
import com.taskflow.taskflowbackend.repository.WorkspaceRepository;
import com.taskflow.taskflowbackend.security.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final WorkspaceRepository workspaceRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final EmailService emailService;

    public UserService(
            UserRepository userRepository,
            WorkspaceRepository workspaceRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            PasswordResetTokenRepository passwordResetTokenRepository,
            EmailVerificationTokenRepository emailVerificationTokenRepository,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.workspaceRepository = workspaceRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.emailVerificationTokenRepository =
                emailVerificationTokenRepository;
        this.emailService = emailService;
    }

    // =========================================================
    // LOAD USER FOR SPRING SECURITY
    // =========================================================

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElseThrow(() ->
                new UsernameNotFoundException(
                        "User not found"
                )
        );

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(
                        "ROLE_" + user.getRole().name()
                )
                .build();
    }

    // =========================================================
    // ADMIN / WORKSPACE REGISTRATION
    // =========================================================

    @Transactional
    public User registerAdmin(
            AdminRegisterRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Registration data is required"
            );
        }

        String name = request.getName() == null
                ? ""
                : request.getName().trim();

        String email = request.getEmail() == null
                ? ""
                : request.getEmail().trim().toLowerCase();

        String password = request.getPassword();

        String workspaceName =
                request.getWorkspaceName() == null
                        ? ""
                        : request.getWorkspaceName().trim();

        if (name.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Name is required"
            );
        }

        if (email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email is required"
            );
        }

        if (password == null ||
                password.length() < 8) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must contain at least 8 characters"
            );
        }

        if (workspaceName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Workspace name is required"
            );
        }

        if (userRepository.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        // =====================================================
        // CREATE WORKSPACE
        // =====================================================

        Workspace workspace = new Workspace();

        workspace.setName(workspaceName);

        workspace.setWorkspaceKey(
                generateWorkspaceKey(workspaceName)
        );

        Workspace savedWorkspace =
                workspaceRepository.save(workspace);

        // =====================================================
        // CREATE ADMIN
        // =====================================================

        User admin = new User();

        admin.setName(name);
        admin.setEmail(email);

        admin.setPassword(
                passwordEncoder.encode(password)
        );

        admin.setRole(Role.ADMIN);

        // New account must verify email
        admin.setEmailVerified(false);

        admin.setWorkspace(savedWorkspace);

        User savedAdmin =
                userRepository.save(admin);

        // =====================================================
        // REMOVE OLD VERIFICATION TOKEN
        // =====================================================

        emailVerificationTokenRepository.deleteByUserId(
                savedAdmin.getId()
        );

        // =====================================================
        // CREATE VERIFICATION TOKEN
        // =====================================================

        String token =
                UUID.randomUUID().toString();

        EmailVerificationToken verificationToken =
                new EmailVerificationToken();

        verificationToken.setToken(token);
        verificationToken.setUser(savedAdmin);

        verificationToken.setExpiryDate(
                LocalDateTime.now().plusHours(24)
        );

        emailVerificationTokenRepository.save(
                verificationToken
        );

        // =====================================================
        // SEND VERIFICATION EMAIL
        // =====================================================

        try {

            emailService.sendVerificationEmail(
                    savedAdmin.getEmail(),
                    savedAdmin.getName(),
                    token
            );

        } catch (Exception e) {

            System.err.println(
                    "Admin was created, but verification email could not be sent."
            );

            e.printStackTrace();
        }

        return savedAdmin;
    }

    // =========================================================
    // GENERATE UNIQUE WORKSPACE KEY
    // =========================================================

    private String generateWorkspaceKey(
            String workspaceName) {

        String prefix = workspaceName
                .replaceAll("[^A-Za-z0-9]", "")
                .toUpperCase();

        if (prefix.length() > 8) {
            prefix = prefix.substring(0, 8);
        }

        if (prefix.isBlank()) {
            prefix = "TASKFLOW";
        }

        String key;

        do {

            String randomPart =
                    UUID.randomUUID()
                            .toString()
                            .replace("-", "")
                            .substring(0, 6)
                            .toUpperCase();

            key = prefix + "-" + randomPart;

        } while (
                workspaceRepository
                        .findByWorkspaceKey(key)
                        .isPresent()
        );

        return key;
    }

    // =========================================================
    // GET ALL USERS
    // =========================================================

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // =========================================================
    // GET USER BY EMAIL
    // =========================================================

    public User getUserByEmail(String email) {

        if (email == null ||
                email.trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email is required"
            );
        }

        return userRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                )
        );
    }

    // =========================================================
    // LOGIN
    // =========================================================

    public LoginResponse login(
            LoginRequest loginRequest) {

        if (loginRequest == null ||
                loginRequest.getEmail() == null ||
                loginRequest.getPassword() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email and password are required"
            );
        }

        String email =
                loginRequest.getEmail()
                        .trim()
                        .toLowerCase();

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Invalid email or password"
                                )
                        );

        // =====================================================
        // PASSWORD CHECK
        // =====================================================

        if (!passwordEncoder.matches(
                loginRequest.getPassword(),
                user.getPassword()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // =====================================================
        // EMAIL VERIFICATION CHECK
        // =====================================================

        if (!user.isEmailVerified()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Please verify your email before logging in"
            );
        }

        // =====================================================
        // JWT
        // =====================================================

        String token =
                jwtService.generateToken(
                        user.getEmail()
                );

        return new LoginResponse(
                token,
                user.getRole().name(),
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }

    // =========================================================
    // VERIFY EMAIL
    // =========================================================

    @Transactional
    public void verifyEmail(String token) {

        if (token == null ||
                token.trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Verification token is required"
            );
        }

        EmailVerificationToken verificationToken =
                emailVerificationTokenRepository
                        .findByToken(token)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Invalid verification token"
                                )
                        );

        if (verificationToken.getExpiryDate()
                .isBefore(LocalDateTime.now())) {

            emailVerificationTokenRepository.delete(
                    verificationToken
            );

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Verification link has expired"
            );
        }

        User user =
                verificationToken.getUser();

        user.setEmailVerified(true);

        userRepository.save(user);

        // One-time verification token
        emailVerificationTokenRepository.delete(
                verificationToken
        );
    }

    // =========================================================
    // FORGOT PASSWORD
    // =========================================================

    @Transactional
    public void forgotPassword(
            ForgotPasswordRequest request) {

        if (request == null ||
                request.getEmail() == null ||
                request.getEmail().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email is required"
            );
        }

        String email =
                request.getEmail()
                        .trim()
                        .toLowerCase();

        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "No account found with this email"
                                )
                        );

        // Remove previous token
        passwordResetTokenRepository.deleteByUserId(
                user.getId()
        );

        String token =
                UUID.randomUUID().toString();

        PasswordResetToken resetToken =
                new PasswordResetToken();

        resetToken.setToken(token);
        resetToken.setUser(user);

        resetToken.setExpiryDate(
                LocalDateTime.now().plusMinutes(15)
        );

        passwordResetTokenRepository.save(
                resetToken
        );

        emailService.sendPasswordResetEmail(
                user.getEmail(),
                user.getName(),
                token
        );
    }

    // =========================================================
    // RESET PASSWORD
    // =========================================================

    @Transactional
    public void resetPassword(
            ResetPasswordRequest request) {

        if (request == null ||
                request.getToken() == null ||
                request.getToken().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Reset token is required"
            );
        }

        if (request.getNewPassword() == null ||
                request.getNewPassword().length() < 8) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must contain at least 8 characters"
            );
        }

        PasswordResetToken resetToken =
                passwordResetTokenRepository
                        .findByToken(
                                request.getToken()
                        )
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Invalid reset token"
                                )
                        );

        if (resetToken.getExpiryDate()
                .isBefore(LocalDateTime.now())) {

            passwordResetTokenRepository.delete(
                    resetToken
            );

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Reset token has expired"
            );
        }

        User user =
                resetToken.getUser();

        user.setPassword(
                passwordEncoder.encode(
                        request.getNewPassword()
                )
        );

        userRepository.save(user);

        // One-time reset token
        passwordResetTokenRepository.delete(
                resetToken
        );
    }
}