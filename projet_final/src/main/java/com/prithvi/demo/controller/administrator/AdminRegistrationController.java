package com.prithvi.demo.controller.administrator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminRegistrationController {

    @Autowired
    private AdministratorService administratorService;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public String registerAdmin(Administrator administrator, RedirectAttributes redirectAttributes) {
        try {
            if (userService.isUsernameAlreadyUsed(administrator.getUsername())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Registration failed: Username already exists");
                return "redirect:/admin/administrators";
            }
            // Encode the password
            administrator.setPassword(passwordEncoder.encode(administrator.getPassword()));
            administrator.setRole("ROLE_ADMIN");
            // Save the administrator
            administratorService.saveAdministrator(administrator);
            redirectAttributes.addFlashAttribute("successMessage", "Registration successful");
            return "redirect:/admin/administrators";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Registration failed: " + e.getMessage());
            return "redirect:/admin/administrators";
        }
    }
}
