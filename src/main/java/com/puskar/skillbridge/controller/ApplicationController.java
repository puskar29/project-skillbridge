package com.puskar.skillbridge.controller;

import com.puskar.skillbridge.dao.ApplicationDao;
import com.puskar.skillbridge.dao.InternshipDao;
import com.puskar.skillbridge.dao.StudentDao;
import com.puskar.skillbridge.model.Application;
import com.puskar.skillbridge.model.ApplicationStatus;
import com.puskar.skillbridge.model.Internship;
import com.puskar.skillbridge.model.Student;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

@Controller
public class ApplicationController {
    private final ApplicationDao applicationDao;
    private final StudentDao studentDao;
    private final InternshipDao internshipDao;

    public ApplicationController(
            ApplicationDao applicationDao,
            StudentDao studentDao,
            InternshipDao internshipDao) {
        this.applicationDao = applicationDao;
        this.studentDao = studentDao;
        this.internshipDao = internshipDao;
    }

    @PostMapping("/student/internships/{id}/apply")
    public String apply(
            @PathVariable Long id,
            Principal principal) {

        String result = processApplication(id, principal);
        return switch (result) {
            case "applied" -> "redirect:/index?applied";
            case "expired" -> "redirect:/opportunity?error=expired#internships";
            case "resume-required" -> "redirect:/opportunity?error=resume-required#internships";
            default -> "redirect:/opportunity?error=" + result;
        };
    }

    @PostMapping(value = "/student/internships/{id}/apply", headers = "X-Requested-With=XMLHttpRequest")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> applyAjax(
            @PathVariable Long id,
            Principal principal) {

        String result = processApplication(id, principal);
        return switch (result) {
            case "applied" -> ResponseEntity.ok(Map.of(
                    "ok", true,
                    "status", "applied",
                    "message", "Application submitted successfully!"
            ));
            case "resume-required" -> ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "ok", false,
                    "status", "resume-required",
                    "message", "Please upload your PDF resume in your profile before applying for an internship."
            ));
            case "already-applied" -> ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "ok", false,
                    "status", "already-applied",
                    "message", "You have already applied for this internship."
            ));
            case "expired" -> ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "ok", false,
                    "status", "expired",
                    "message", "This opportunity's deadline has passed, so it is no longer open."
            ));
            default -> ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "ok", false,
                    "status", "inactive",
                    "message", "This opportunity is no longer active."
            ));
        };
    }

    private String processApplication(Long id, Principal principal) {
        Student student = studentDao
                .findByEmailIgnoreCase(principal.getName())
                .orElseThrow();

        Internship internship = internshipDao
                .findById(id)
                .orElseThrow();

        if (!internship.isActive()) {
            return "inactive";
        }

        if (internship.getDeadline() != null && internship.getDeadline().isBefore(LocalDate.now())) {
            return "expired";
        }

        if (student.getResumeFile() == null || student.getResumeFile().isBlank()) {
            return "resume-required";
        }

        Optional<Application> existing = applicationDao.findByStudentAndInternship(student, internship);
        if (existing.isPresent()) {
            if (existing.get().getStatus() != ApplicationStatus.CANCELLED) {
                return "already-applied";
            }
            // Previously cancelled — allow the student to apply again.
            applicationDao.delete(existing.get());
            applicationDao.flush();
        }

        Application application = new Application();
        application.setStudent(student);
        application.setInternship(internship);
        applicationDao.save(application);

        return "applied";
    }

    @PostMapping("/student/applications/{id}/cancel")
    public String cancelApplication(
            @PathVariable Long id,
            Principal principal) {

        Student student = studentDao
                .findByEmailIgnoreCase(principal.getName())
                .orElseThrow();

        Application application = applicationDao.findById(id).orElseThrow();

        // Only the owner of the application may cancel it.
        if (!application.getStudent().getId().equals(student.getId())) {
            return "redirect:/student/dashboard#applications";
        }

        if (application.getStatus() != ApplicationStatus.CANCELLED) {
            application.setStatus(ApplicationStatus.CANCELLED);
            applicationDao.save(application);
        }

        return "redirect:/student/dashboard?cancelled#applications";
    }
}
