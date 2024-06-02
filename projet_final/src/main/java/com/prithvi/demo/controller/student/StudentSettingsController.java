package com.prithvi.demo.controller.student;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Student;
import com.prithvi.demo.service.CourseService;
import com.prithvi.demo.service.StudentService;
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
@RequestMapping("/student")
public class StudentSettingsController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/settings")
    public String showSettings(Model model) {
        Student student = getCurrentLoggedStudent();
        if (student != null) {
            List<Course> courses = student.getCourses();
            model.addAttribute("student", student);
            model.addAttribute("courses", courses);
            return "student/settings";
        }
        model.addAttribute("error", "Unable to fetch student details");
        return "redirect:/student/dashboard";
    }

    @PostMapping("/updateSettings")
    public String updateSettings(@RequestParam("username") String username,
            @RequestParam("email") String email,
            @RequestParam("oldPassword") String oldPassword,
            @RequestParam("newPassword") String newPassword,
            @RequestParam(value = "tutorStatus", required = false) boolean tutorStatus,
            @RequestParam(value = "monitorStatus", required = false) boolean monitorStatus,
            @RequestParam(value = "tutorCourses", required = false) List<Long> tutorCourses,
            @RequestParam(value = "monitorCourses", required = false) List<Long> monitorCourses,
            RedirectAttributes redirectAttributes) {
        Student student = getCurrentLoggedStudent();
        if (student != null) {
            // Verify the old password before making any updates
            if (!passwordEncoder.matches(oldPassword, student.getPassword())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Incorrect old password.");
                return "redirect:/student/settings";
            }

            try {
                student.setUsername(username);
                student.setEmail(email);

                // Update password if not empty or null and old password is correct
                if (newPassword != null && !newPassword.isEmpty()) {
                    student.setPassword(passwordEncoder.encode(newPassword));
                }

                // Update tutor status and courses
                student.setTutor(tutorStatus);
                if (tutorCourses != null) {
                    List<Course> tutorCourseList = courseService.findAllById(tutorCourses);
                    student.setTutorCourses(tutorCourseList);
                } else {
                    student.setTutorCourses(null);
                }

                // Update monitor status and courses
                student.setMonitor(monitorStatus);
                if (monitorCourses != null) {
                    List<Course> monitorCourseList = courseService.findAllById(monitorCourses);
                    student.setMonitorCourses(monitorCourseList);
                } else {
                    student.setMonitorCourses(null);
                }

                studentService.saveStudent(student);
                redirectAttributes.addFlashAttribute("successMessage", "Settings updaté avec succès");
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("errorMessage", "Erreur avec la mise a jour des settings" + e.getMessage());
            }
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Utilisateur pas trouvé ou connecté");
        }
        return "redirect:/student/settings";
    }

    private Student getCurrentLoggedStudent() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.User) {
            String username = ((org.springframework.security.core.userdetails.User) authentication.getPrincipal())
                    .getUsername();
            return studentService.findByUsername(username);
        }
        return null;
    }
}
