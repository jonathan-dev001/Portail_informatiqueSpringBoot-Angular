package com.prithvi.demo.controller.administrator;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminProfessorsManagementController {

    @Autowired
    private ProfessorService professorService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/professors")
    public String listProfessors(Model model) {
        Iterable<Professor> professors = professorService.findAllProfessors();
        model.addAttribute("professors", professors);
        return "administrator/professors";
    }

    @GetMapping("/deleteProfessor/{id}")
    public String deleteProfessor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        professorService.deleteProfessor(id);
        redirectAttributes.addFlashAttribute("successMessage", "Professor successfully deleted.");
        return "redirect:/admin/professors";
    }

    @PostMapping("/changePasswordProfessor")
    public String changePassword(Long professorId, String newPassword, RedirectAttributes redirectAttributes) {
        Optional<Professor> professorOptional = professorService.findProfessorById(professorId);
        if (professorOptional.isPresent()) {
            Professor professor = professorOptional.get();
            professor.setPassword(passwordEncoder.encode(newPassword));
            professorService.saveProfessor(professor);
            redirectAttributes.addFlashAttribute("successMessage",
                    professor.getUsername() + " Password successfully changed.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Professor not found.");
        }
        return "redirect:/admin/professors";
    }

    @GetMapping("/toggleProfessorStatus/{id}")
    public String toggleProfessorStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Professor> professorOptional = professorService.findProfessorById(id);
        if (professorOptional.isPresent()) {
            Professor professor = professorOptional.get();
            professor.setActive(!professor.getActive()); // Toggle the active status
            professorService.saveProfessor(professor);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Status changed successfully for " + professor.getUsername());
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Professor not found.");
        }
        return "redirect:/admin/professors";
    }

}
