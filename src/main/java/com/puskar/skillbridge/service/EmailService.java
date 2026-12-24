package com.puskar.skillbridge.service;

import com.puskar.skillbridge.model.Application;
import com.puskar.skillbridge.model.Organizer;
import com.puskar.skillbridge.model.Registration;
import com.puskar.skillbridge.model.Student;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

/** Sends decision and interview/next-step emails to students. */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String from;
    private final String baseUrl;
    private final boolean enabled;
    private final String username;
    private final String password;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${app.mail.from:}") String from,
            @Value("${app.base-url:http://localhost:9000}") String baseUrl,
            @Value("${app.mail.enabled:true}") boolean enabled,
            @Value("${spring.mail.username:}") String username,
            @Value("${spring.mail.password:}") String password) {
        this.mailSender = mailSender;
        this.from = from;
        this.baseUrl = baseUrl;
        this.enabled = enabled;
        this.username = username;
        this.password = password;
    }

    public void sendApplicationDecision(Application application, Organizer organizer) {
        Student student = application.getStudent();
        send(student, organizer,
                application.getInternship().getTitle(),
                "Internship Application",
                application.getStatus().name(),
                application.getDecisionNote(),
                false,
                "My Applications");
    }

    public void sendApplicationNote(Application application, Organizer organizer) {
        Student student = application.getStudent();
        send(student, organizer,
                application.getInternship().getTitle(),
                "Internship Application",
                application.getStatus().name(),
                application.getDecisionNote(),
                true,
                "My Applications");
    }

    public void sendRegistrationDecision(Registration registration, Organizer organizer) {
        Student student = registration.getStudent();
        send(student, organizer,
                registration.getWorkshop().getTitle(),
                "Workshop Registration",
                registration.getStatus().name(),
                registration.getDecisionNote(),
                false,
                "My Registrations");
    }

    public void sendRegistrationNote(Registration registration, Organizer organizer) {
        Student student = registration.getStudent();
        send(student, organizer,
                registration.getWorkshop().getTitle(),
                "Workshop Registration",
                registration.getStatus().name(),
                registration.getDecisionNote(),
                true,
                "My Registrations");
    }

    private void send(Student student, Organizer organizer, String opportunityTitle,
                      String opportunityKind, String status, String note,
                      boolean detailsOnly, String dashboardSection) {

        if (!enabled) {
            log.info("Email notifications disabled (app.mail.enabled=false); skipping {}", status);
            return;
        }
        if (isPlaceholder(username) || isPlaceholder(password) || isPlaceholder(from)) {
            log.warn("Email not configured (set spring.mail.username and spring.mail.password in "
                    + "application.properties); skipping {} email to {}", status, student.getEmail());
            return;
        }
        if (student.getEmail() == null || student.getEmail().isBlank()) {
            log.warn("Student has no email address; skipping notification");
            return;
        }

        String subject = detailsOnly
                ? "SkillBridge: Update on your " + opportunityKind.toLowerCase() + " - " + opportunityTitle
                : "SkillBridge: " + statusLabel(status) + " - " + opportunityTitle;

        String headline = detailsOnly
                ? "An update about your " + opportunityKind.toLowerCase()
                : "Your " + opportunityKind.toLowerCase() + " is " + statusLabel(status).toLowerCase();

        String message = switch (status) {
            case "APPROVED", "CONFIRMED" ->
                    "Congratulations! Your " + opportunityKind.toLowerCase() + " for <strong>"
                            + esc(opportunityTitle) + "</strong> has been " + statusLabel(status).toLowerCase() + ".";
            case "REJECTED" ->
                    "Thank you for applying to <strong>" + esc(opportunityTitle)
                            + "</strong>. Unfortunately, your application was not selected this time.";
            case "CANCELLED" ->
                    "Your registration for <strong>" + esc(opportunityTitle)
                            + "</strong> has been cancelled.";
            default -> "The status of your " + opportunityKind.toLowerCase() + " for <strong>"
                    + esc(opportunityTitle) + "</strong> is now " + statusLabel(status).toLowerCase() + ".";
        };

        String body = """
                <div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;color:#1e293b;line-height:1.6">
                  <h2 style="color:#0d47a1;margin-bottom:4px">SkillBridge</h2>
                  <p>Hi %s,</p>
                  <h3 style="margin:8px 0">%s</h3>
                  <p>%s</p>
                  %s
                  <p style="margin-top:22px"><strong>Contact the organizer</strong><br>
                    %s<br>
                    %s%s%s
                  </p>
                  <p>You can also view this update in your SkillBridge dashboard (%s):
                    <a href="%s/login">%s/login</a>
                  </p>
                  <p style="font-size:12px;color:#64748b">This is an automated message from SkillBridge.
                    You can reply directly to this email to contact the organizer.</p>
                </div>
                """.formatted(
                esc(nullToEmpty(student.getFirstName())),
                esc(headline),
                message,
                note == null || note.isBlank() ? "" :
                        "<div style=\"background:#e3f2fd;border-left:4px solid #0d47a1;padding:12px 16px;"
                                + "border-radius:6px;margin:16px 0\"><strong>"
                                + (detailsOnly ? "Interview / Next Steps" : "Details")
                                + "</strong><br>" + esc(note).replace("\r\n", "\n").replace("\r", "\n").replace("\n", "<br>") + "</div>",
                esc(nullToEmpty(organizer.getOrganizationName())),
                esc(nullToEmpty(organizer.getFirstName()) + " " + nullToEmpty(organizer.getLastName())).trim(),
                isBlank(organizer.getEmail()) ? "" : "<br>" + esc(organizer.getEmail()),
                isBlank(organizer.getPhone()) ? "" : "<br>" + esc(organizer.getPhone()),
                dashboardSection,
                esc(baseUrl), esc(baseUrl));

        try {
            var mimeMessage = mailSender.createMimeMessage();
            var helper = new MimeMessageHelper(mimeMessage, false, "UTF-8");
            helper.setTo(student.getEmail());
            helper.setFrom(from);
            if (!isPlaceholder(organizer.getEmail())) {
                helper.setReplyTo(organizer.getEmail());
            }
            helper.setSubject(subject);
            helper.setText(body, true);
            mailSender.send(mimeMessage);
            log.info("Sent {} email for '{}' to {}", status, opportunityTitle, student.getEmail());
        } catch (MailException | MessagingException ex) {
            log.error("Failed to send {} email to {} for '{}': {}",
                    status, student.getEmail(), opportunityTitle, ex.getMessage());
        }
    }

    private static String statusLabel(String status) {
        return switch (status) {
            case "APPROVED" -> "Approved";
            case "REJECTED" -> "Rejected";
            case "CONFIRMED" -> "Confirmed";
            case "CANCELLED" -> "Cancelled";
            default -> status;
        };
    }

    private static boolean isPlaceholder(String value) {
        return isBlank(value)
                || value.startsWith("your-")
                || value.contains("your-email@gmail.com")
                || value.contains("your-app-password");
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String esc(String value) {
        return HtmlUtils.htmlEscape(value);
    }
}
