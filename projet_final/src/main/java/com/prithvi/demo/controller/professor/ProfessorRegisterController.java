package com.prithvi.demo.controller.professor;

import com.prithvi.demo.model.Professor;
import com.prithvi.demo.service.ProfessorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/professor")
public class ProfessorRegisterController {

    @Autowired
    private ProfessorService professorService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/register")
    public ModelAndView showRegistrationForm() {
        ModelAndView modelAndView = new ModelAndView("professor/register");
        modelAndView.addObject("professor", new Professor());
        return modelAndView;
    }

    @PostMapping("/register")
    public ModelAndView registerProfessor(@ModelAttribute("professor") @Valid Professor professor, BindingResult result) {
        ModelAndView modelAndView = new ModelAndView("professor/register");

        if (result.hasErrors()) {
            return modelAndView;
        }

        // Check if the username already exists
        if (professorService.existsByUsername(professor.getUsername())) {
            modelAndView.addObject("errorUsername", "Le nom d'utilisateur fourni existe déjà");
            return modelAndView;
        }

        // Check if the email already exists
        if (professorService.existsByEmail(professor.getEmail())) {
            modelAndView.addObject("errorEmail", "L'email fourni existe déjà");
            return modelAndView;
        }

        professor.setPassword(passwordEncoder.encode(professor.getPassword()));
        professor.setRole("ROLE_PROFESSOR");
        professorService.saveProfessor(professor);
        modelAndView.addObject("success", "Inscription réussie !");
        return modelAndView;
    }

}
