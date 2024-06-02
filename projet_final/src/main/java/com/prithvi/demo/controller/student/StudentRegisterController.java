package com.prithvi.demo.controller.student;

import com.prithvi.demo.model.Student;
import com.prithvi.demo.service.StudentService;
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
@RequestMapping("/student")
public class StudentRegisterController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/register")
    public ModelAndView showRegistrationForm() {
        ModelAndView modelAndView = new ModelAndView("student/register");
        modelAndView.addObject("student", new Student());
        return modelAndView;
    }

    @PostMapping("/register")
    public ModelAndView registerStudent(@ModelAttribute("student") @Valid Student student, BindingResult result) {
        ModelAndView modelAndView = new ModelAndView("student/register");

        if (result.hasErrors()) {
            return modelAndView;
        }

        if (studentService.existsByUsername(student.getUsername())) {
            modelAndView.addObject("errorUsername", "Le nom d'utilisateur fourni existe déjà");
            return modelAndView;
        }

        if (studentService.existsByEmail(student.getEmail())) {
            modelAndView.addObject("errorEmail", "L'email fourni existe déjà");
            return modelAndView;
        }

        student.setPassword(passwordEncoder.encode(student.getPassword()));
        student.setRole("ROLE_STUDENT");
        studentService.saveStudent(student);
        modelAndView.addObject("success", "Inscription réussie !");
        return modelAndView;
    }




}
