package com.puskar.skillbridge.controller;

import com.puskar.skillbridge.dao.RegistrationDao;
import com.puskar.skillbridge.dao.StudentDao;
import com.puskar.skillbridge.dao.WorkshopDao;
import com.puskar.skillbridge.model.Registration;
import com.puskar.skillbridge.model.RegistrationStatus;
import com.puskar.skillbridge.model.Student;
import com.puskar.skillbridge.model.Workshop;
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
public class RegistrationController {
    private final RegistrationDao registrationDao;
    private final StudentDao studentDao;
    private final WorkshopDao workshopDao;

    public RegistrationController(
            RegistrationDao registrationDao,
            StudentDao studentDao,
            WorkshopDao workshopDao) {
        this.registrationDao = registrationDao;
        this.studentDao = studentDao;
        this.workshopDao = workshopDao;
    }

    @PostMapping("/student/workshops/{id}/register")
    public String register(
            @PathVariable Long id,
            Principal principal) {

        String result = processRegistration(id, principal);
        return switch (result) {
            case "registered" -> "redirect:/opportunity?registered#workshops";
            case "expired" -> "redirect:/opportunity?error=expired#workshops";
            default -> "redirect:/opportunity?error=" + result;
        };
    }

    @PostMapping(value = "/student/workshops/{id}/register", headers = "X-Requested-With=XMLHttpRequest")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> registerAjax(
            @PathVariable Long id,
            Principal principal) {

        String result = processRegistration(id, principal);
        return switch (result) {
            case "registered" -> ResponseEntity.ok(Map.of(
                    "ok", true,
                    "status", "registered",
                    "message", "Successfully registered! Your workshop registration has been submitted."
            ));
            case "already-registered" -> ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "ok", false,
                    "status", "already-registered",
                    "message", "You have already registered for this workshop."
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

    private String processRegistration(Long id, Principal principal) {
        Student student = studentDao
                .findByEmailIgnoreCase(principal.getName())
                .orElseThrow();

        Workshop workshop = workshopDao
                .findById(id)
                .orElseThrow();

        if (!workshop.isActive()) {
            return "inactive";
        }

        if (workshop.getDeadline() != null && workshop.getDeadline().isBefore(LocalDate.now())) {
            return "expired";
        }

        if (registrationDao.existsByStudentAndWorkshop(student, workshop)) {
            return "already-registered";
        }

        Registration registration = new Registration();
        registration.setStudent(student);
        registration.setWorkshop(workshop);
        registrationDao.save(registration);

        return "registered";
    }

}
