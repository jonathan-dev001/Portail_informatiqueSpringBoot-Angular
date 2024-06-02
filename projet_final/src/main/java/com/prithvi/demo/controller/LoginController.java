package com.prithvi.demo.controller;

import com.prithvi.demo.service.AdministratorService;
import com.prithvi.demo.service.ProfessorService;
import com.prithvi.demo.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @Autowired
    private StudentService studentService;
    @Autowired
    private ProfessorService professorService;
    @Autowired
    private AdministratorService administratorService;

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";  // Just return the login view
    }

    @GetMapping("/default")
    public String defaultAfterLogin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) auth.getPrincipal();
            String username = userDetails.getUsername();
            if (administratorService.existsByUsername(username)) {
                return "redirect:/admin/dashboard";
            } else if (professorService.existsByUsername(username)) {
                return "redirect:/professor/dashboard";
            } else if (studentService.existsByUsername(username)) {
                return "redirect:/student/dashboard";
            }
        }
        return "redirect:/";  // Redirect to home if the role is not recognized or not authenticated
    }
}
