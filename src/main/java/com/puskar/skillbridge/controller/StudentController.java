package com.puskar.skillbridge.controller;

import com.puskar.skillbridge.config.SessionUser;
import com.puskar.skillbridge.dao.ApplicationDao;
import com.puskar.skillbridge.dao.RegistrationDao;
import com.puskar.skillbridge.dao.StudentDao;
import com.puskar.skillbridge.model.Student;
import com.puskar.skillbridge.service.InternshipService;
import com.puskar.skillbridge.service.UploadService;
import com.puskar.skillbridge.service.WorkshopService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Controller
public class StudentController {

    private final StudentDao studentDao;
    private final InternshipService internshipService;
    private final WorkshopService workshopService;
    private final UploadService uploadService;
    private final ApplicationDao applicationDao;
    private final RegistrationDao registrationDao;


    public StudentController(StudentDao studentDao, InternshipService internshipService, WorkshopService workshopService, UploadService uploadService, ApplicationDao applicationDao, RegistrationDao registrationDao) {
        this.studentDao = studentDao;
        this.internshipService = internshipService;
        this.workshopService = workshopService;
        this.uploadService = uploadService;
        this.applicationDao = applicationDao;
        this.registrationDao = registrationDao;
    }

    @GetMapping({"/student/dashboard", "/student/home"})
    public String StudentProfile(Model model, Principal principal){

        Student student = studentDao
                .findByEmailIgnoreCase(principal.getName())
                .orElseThrow();

        model.addAttribute("student", student);
        model.addAttribute(
                "applications",
                applicationDao.findByStudentOrderByAppliedAtDesc(student)
        );
        model.addAttribute(
                "registrations",
                registrationDao.findByStudentOrderByRegisteredAtDesc(student)
        );


        model.addAttribute("internships", internshipService.getActiveInternships());
        model.addAttribute("workshops", workshopService.getActiveWorkshops());

        return "student/dashboard";
    }

    @GetMapping("/student/profile")
    public String studentProfile(Model model, Principal principal) {
        if (principal == null) return "redirect:/login";
        Student student = studentDao.findByEmailIgnoreCase(principal.getName()).orElseThrow();
        model.addAttribute("student", student);
        model.addAttribute("memberSince", student.getCreatedAt() == null ? null
                : student.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH)));
        return "student/profile";
    }

    @GetMapping("/student/profile/edit")
    public String editStudentProfile(Model model, Principal principal) {
        if (principal == null) return "redirect:/login";
        Student student = studentDao.findByEmailIgnoreCase(principal.getName()).orElseThrow();
        model.addAttribute("student", student);
        return "student/edit-profile";
    }

    @PostMapping({"/student/profile/update", "/studnet/profile/update"})
    public String updateProfile(@ModelAttribute Student studentForm,
                                @RequestParam(required = false) String skillsInput,
                                Principal principal,
                                HttpSession session){
        if (principal == null) return "redirect:/login";

        Student student = studentDao.findByEmailIgnoreCase(principal.getName()).orElseThrow();
        student.setFirstName(studentForm.getFirstName());
        student.setLastName(studentForm.getLastName());
        student.setPhone(studentForm.getPhone());
        student.setCollege(studentForm.getCollege());
        student.setMajor(studentForm.getMajor());
        student.setGraduationYear(studentForm.getGraduationYear());
        student.setStudyYear(studentForm.getStudyYear());
        student.setDateOfBirth(studentForm.getDateOfBirth());
        student.setGender(studentForm.getGender());

        if (skillsInput != null) {
            List<String> skillList = new ArrayList<>();
            for (String skill : skillsInput.split(",")) {
                String trimmed = skill.trim();
                if (!trimmed.isEmpty() && !skillList.contains(trimmed)) {
                    skillList.add(trimmed);
                }
            }
            student.setSkills(skillList);
        } else if (studentForm.getSkills() != null && !studentForm.getSkills().isEmpty()) {
            student.setSkills(studentForm.getSkills());
        }

        studentDao.save(student);
        SessionUser.set(session, student);
        return "redirect:/student/profile?success";
    }

    @PostMapping("/student/profile/photo")
    public String uploadStudentPhoto(
            @RequestParam("profileImage") MultipartFile imageFile,
            Principal principal,
            HttpSession session) {

        if (principal == null) {
            return "redirect:/login";
        }

        Student student = studentDao
                .findByEmailIgnoreCase(principal.getName())
                .orElseThrow();

        String fileName = uploadService.uploadProfileImg(imageFile);

        if (fileName != null) {
            student.setProfileImage(fileName);
            studentDao.save(student);
            SessionUser.set(session, student);
        }

        return "redirect:/student/profile";
    }

    @PostMapping("/student/profile/resume")
    public String uploadResume(
            @RequestParam("resumeFile") MultipartFile resumeFile,
            Principal principal,
            HttpSession session) {
        if (principal == null) {
            return "redirect:/login";
        }

        Student student = studentDao.findByEmailIgnoreCase(principal.getName()).orElseThrow();
        String fileName = uploadService.uploadResumePdf(resumeFile);
        if (fileName != null) {
            student.setResumeFile(fileName);
            studentDao.save(student);
            SessionUser.set(session, student);
            return "redirect:/student/profile?resumeSuccess";
        }

        return "redirect:/student/profile?resumeError";
    }
}
