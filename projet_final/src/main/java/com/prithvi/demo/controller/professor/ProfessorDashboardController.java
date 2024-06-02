package com.prithvi.demo.controller.professor;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/professor")
public class ProfessorDashboardController {

    @GetMapping("/dashboard")
    public String professorDashboard() {
        return "professor/dashboard";
    }

}
