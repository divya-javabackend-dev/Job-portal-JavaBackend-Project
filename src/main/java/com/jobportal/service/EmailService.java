package com.jobportal.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

// =====================================================
// FILE: src/main/java/com/jobportal/service/EmailService.java
// PURPOSE: Sends HTML emails for registration, applications, status updates
// @Async → Runs in background thread, won't slow down API response
// =====================================================

@Service
@RequiredArgsConstructor
@Slf4j
@EnableAsync
public class EmailService {

    private final JavaMailSender mailSender;

    @Async
    public void sendWelcomeEmail(String toEmail, String name) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(toEmail);
            helper.setSubject("Welcome to Job Portal! 🎉");
            helper.setText(welcomeEmailHtml(name), true);
            mailSender.send(message);
            log.info("Welcome email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send welcome email to {}: {}", toEmail, e.getMessage());
        }
    }

    @Async
    public void sendApplicationConfirmation(String toEmail, String name, String jobTitle, String company) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(toEmail);
            helper.setSubject("Application Submitted: " + jobTitle + " at " + company);
            helper.setText(applicationConfirmationHtml(name, jobTitle, company), true);
            mailSender.send(message);
            log.info("Application confirmation sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send application confirmation to {}: {}", toEmail, e.getMessage());
        }
    }

    @Async
    public void sendStatusUpdateEmail(String toEmail, String name, String jobTitle, String company, String status) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(toEmail);
            helper.setSubject("Application Update: " + jobTitle + " at " + company);
            helper.setText(statusUpdateHtml(name, jobTitle, company, status), true);
            mailSender.send(message);
            log.info("Status update email sent to: {} (status: {})", toEmail, status);
        } catch (Exception e) {
            log.error("Failed to send status update email to {}: {}", toEmail, e.getMessage());
        }
    }

    private String welcomeEmailHtml(String name) {
        return """
            <html><body style="font-family:Arial,sans-serif;max-width:600px;margin:0 auto">
            <div style="background:#4CAF50;color:white;padding:20px;text-align:center">
                <h1>Welcome to Job Portal! 🎉</h1></div>
            <div style="padding:20px">
                <p>Hi <strong>%s</strong>,</p>
                <p>Your account has been created successfully! Start exploring jobs today.</p>
                <p>Best regards,<br>Job Portal Team</p>
            </div></body></html>""".formatted(name);
    }

    private String applicationConfirmationHtml(String name, String jobTitle, String company) {
        return """
            <html><body style="font-family:Arial,sans-serif;max-width:600px;margin:0 auto">
            <div style="background:#2196F3;color:white;padding:20px;text-align:center">
                <h1>Application Submitted ✅</h1></div>
            <div style="padding:20px">
                <p>Hi <strong>%s</strong>,</p>
                <p>Your application for <strong>%s</strong> at <strong>%s</strong> has been received.</p>
                <p>We'll notify you when the employer reviews your application.</p>
                <p>Best regards,<br>Job Portal Team</p>
            </div></body></html>""".formatted(name, jobTitle, company);
    }

    private String statusUpdateHtml(String name, String jobTitle, String company, String status) {
        String color = switch (status) {
            case "ACCEPTED" -> "#4CAF50";
            case "REJECTED" -> "#f44336";
            default -> "#FF9800";
        };
        return """
            <html><body style="font-family:Arial,sans-serif;max-width:600px;margin:0 auto">
            <div style="background:%s;color:white;padding:20px;text-align:center">
                <h1>Application Status Update</h1></div>
            <div style="padding:20px">
                <p>Hi <strong>%s</strong>,</p>
                <p>Your application for <strong>%s</strong> at <strong>%s</strong> status is now:
                <strong style="color:%s">%s</strong></p>
                <p>Best regards,<br>Job Portal Team</p>
            </div></body></html>""".formatted(color, name, jobTitle, company, color, status);
    }
}
