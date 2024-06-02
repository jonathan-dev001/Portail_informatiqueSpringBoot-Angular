package com.prithvi.demo.controller.professor;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Professor;
import com.prithvi.demo.service.CourseService;
import com.prithvi.demo.service.ProfessorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
@Controller
@RequestMapping("/professor")
public class ProfessorSettingsController {




        @Autowired
        private ProfessorService professorService;

        @Autowired
        private CourseService courseService;

        @Autowired
        private PasswordEncoder passwordEncoder;

        @GetMapping("/settings")
        public String showSettings(Model model) {
            Professor professor = getCurrentLoggedProfessor();
            if (professor != null) {
                List<Course> courses = professor.getCourses();
                model.addAttribute("professor", professor);
                model.addAttribute("courses", courses);
                return "professor/settingsProfesseur";
            }
            model.addAttribute("error", "Unable to fetch student details");
            return "redirect:/professor/dashboard";
        }

        @PostMapping("/updateSettingsProfessor")
        public String updateSettings(@RequestParam("username") String username,
                                     @RequestParam("email") String email,
                                     @RequestParam("oldPassword") String oldPassword,
                                     @RequestParam("newPassword") String newPassword,
                                     @RequestParam(value = "tutorStatus", required = false) boolean tutorStatus,
                                     @RequestParam(value = "monitorStatus", required = false) boolean monitorStatus,
                                     @RequestParam(value = "tutorCourses", required = false) List<Long> tutorCourses,
                                     @RequestParam(value = "monitorCourses", required = false) List<Long> monitorCourses,
                                     RedirectAttributes redirectAttributes) {
            Professor professor = getCurrentLoggedProfessor();
            if (professor != null) {
                // Verify the old password before making any updates
                if (!passwordEncoder.matches(oldPassword, professor.getPassword())) {
                    redirectAttributes.addFlashAttribute("errorMessage", "Incorrect old password.");
                    return "redirect:/student/settings";
                }

                try {
                    professor.setUsername(username);
                    professor.setEmail(email);

                    // Update password if not empty or null and old password is correct
                    if (newPassword != null && !newPassword.isEmpty()) {
                        professor.setPassword(passwordEncoder.encode(newPassword));
                    }


                    professorService.saveProfessor(professor);
                    redirectAttributes.addFlashAttribute("successMessage", "Settings updated successfully!");
                } catch (Exception e) {
                    redirectAttributes.addFlashAttribute("errorMessage", "Error updating settings: " + e.getMessage());
                }
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "User not found or not logged in.");
            }
            return "redirect:/professor/settings";
        }

        private Professor getCurrentLoggedProfessor() {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null
                    && authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.User) {
                String username = ((org.springframework.security.core.userdetails.User) authentication.getPrincipal())
                        .getUsername();
                return professorService.findByUsername(username);
            }
            return null;
        }
    }


