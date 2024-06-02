package com.prithvi.demo.controller.administrator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminLoginController {

    @Autowired
    private AdministratorService administratorService;

    @GetMapping("/login")
    public String showAdminLoginPage() {
        // Simply return the admin login page. Actual login is handled by Spring Security.
        return "administrator/login";
    }

    @GetMapping("/default")
    public String defaultAfterLogin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) auth.getPrincipal();
            String username = userDetails.getUsername();
            Administrator admin = administratorService.findByUsername(username);
            if (admin != null) {
                return "redirect:/admin/dashboard";
            }
        }
        return "redirect:/admin/login";  // Redirect back to login if not authenticated or not admin
    }
}
