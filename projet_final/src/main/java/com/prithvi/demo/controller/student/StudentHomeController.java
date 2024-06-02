package com.prithvi.demo.controller.student;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/student")
public class StudentHomeController {

    @GetMapping("/dashboard")
    public String studentDashboard() {
        return "student/dashboard";
    }

}
