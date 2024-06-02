package com.prithvi.demo.controller.student;

import com.prithvi.demo.model.Professor;
import com.prithvi.demo.model.Student;
import com.prithvi.demo.service.ProfessorService;
import com.prithvi.demo.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/student")
public class StudentProfileController {

    @Autowired
    private StudentService studentService;
    @Autowired
    private ProfessorService professorService;

    @GetMapping("/profile")
    public String showProfile(Model model) {
        Student student = getCurrentLoggedStudent();
        if (student != null) {
            model.addAttribute("student", student);
            model.addAttribute("isStudent", true);
            return "student/profile";
        }
        model.addAttribute("error", "Unable to fetch student details");
        return "redirect:/student/dashboard";
    }

    @GetMapping("/profile/{username}")
    public String showProfileByUsername(@PathVariable String username, Model model,
            RedirectAttributes redirectAttributes) {
        Student student = studentService.findByUsername(username);
        Professor professor = professorService.findByUsername(username);
        if (student != null) {
            model.addAttribute("student", student);
            model.addAttribute("isStudent", true);
            return "student/profile";
        } else if (professor != null) {
            model.addAttribute("professor", professor);
            model.addAttribute("isStudent", false);
            return "student/profile";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Student not found");
            return "redirect:/student/dashboard";
        }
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
