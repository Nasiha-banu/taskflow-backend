package com.taskflow.taskflowbackend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // =========================================================
    // TASK ASSIGNED EMAIL
    // =========================================================

    public void sendTaskAssignedEmail(
            String memberEmail,
            String memberName,
            String adminName,
            String taskTitle,
            String taskDescription) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(memberEmail);
        message.setSubject("New Task Assigned - TaskFlow");

        message.setText(
                "Hello " + memberName + ",\n\n" +

                        "A new task has been assigned to you by "
                        + adminName + ".\n\n" +

                        "Task: " + taskTitle + "\n" +

                        "Description: " + taskDescription + "\n\n" +

                        "Please log in to TaskFlow to view and update your task.\n\n" +

                        "Regards,\n" +
                        "TaskFlow Team"
        );

        mailSender.send(message);
    }

    // =========================================================
    // TASK DELETED EMAIL
    // =========================================================

    public void sendTaskDeletedEmail(
            String memberEmail,
            String memberName,
            String adminName,
            String taskTitle) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(memberEmail);
        message.setSubject("Task Deleted - TaskFlow");

        message.setText(
                "Hello " + memberName + ",\n\n" +

                        "The following task assigned to you has been deleted "
                        + "by " + adminName + ".\n\n" +

                        "Task: " + taskTitle + "\n\n" +

                        "This task is no longer available in TaskFlow.\n\n" +

                        "Regards,\n" +
                        "TaskFlow Team"
        );

        mailSender.send(message);
    }

    // =========================================================
    // PASSWORD RESET EMAIL
    // =========================================================

    public void sendPasswordResetEmail(
            String userEmail,
            String userName,
            String token) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(userEmail);
        message.setSubject("Reset Your TaskFlow Password");

        String resetLink =
                frontendUrl
                        + "/reset-password?token="
                        + token;

        message.setText(
                "Hello " + userName + ",\n\n" +

                        "We received a request to reset your TaskFlow password.\n\n" +

                        "Use the link below to create a new password:\n\n" +

                        resetLink + "\n\n" +

                        "This link will expire in 15 minutes.\n\n" +

                        "If you did not request this password reset, "
                        + "you can safely ignore this email.\n\n" +

                        "Regards,\n" +
                        "TaskFlow Team"
        );

        mailSender.send(message);
    }

    // =========================================================
    // MEMBER INVITATION EMAIL
    // =========================================================

    public void sendInvitationEmail(
            String memberEmail,
            String adminName,
            String invitationToken) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(memberEmail);
        message.setSubject(
                "You're invited to join TaskFlow"
        );

        String invitationLink =
                frontendUrl
                        + "/invite?token="
                        + invitationToken;

        message.setText(
                "Hello,\n\n" +

                        adminName +
                        " has invited you to join their team on TaskFlow.\n\n" +

                        "Click the link below to create your account:\n\n" +

                        invitationLink + "\n\n" +

                        "This invitation expires in 24 hours.\n\n" +

                        "After joining, you will be able to:\n" +
                        "- View your assigned tasks\n" +
                        "- Update task status\n" +
                        "- View your previous work\n" +
                        "- Contact the Admin who assigned your task\n\n" +

                        "Regards,\n" +
                        "TaskFlow Team"
        );

        mailSender.send(message);
    }

    // =========================================================
    // EMAIL VERIFICATION
    // =========================================================

    public void sendVerificationEmail(
            String userEmail,
            String userName,
            String token) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(userEmail);
        message.setSubject(
                "Verify Your TaskFlow Account"
        );

        String verificationLink =
                frontendUrl
                        + "/verify-email?token="
                        + token;

        message.setText(
                "Hello " + userName + ",\n\n" +

                        "Welcome to TaskFlow!\n\n" +

                        "Please verify your email address by clicking "
                        + "the link below:\n\n" +

                        verificationLink + "\n\n" +

                        "This verification link expires in 24 hours.\n\n" +

                        "If you did not create this account, "
                        + "you can safely ignore this email.\n\n" +

                        "Regards,\n" +
                        "TaskFlow Team"
        );

        mailSender.send(message);
    }
}