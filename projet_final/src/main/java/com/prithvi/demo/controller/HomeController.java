package com.prithvi.demo.controller;

import com.prithvi.demo.model.Submission;
import com.prithvi.demo.service.SubmissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private SubmissionService submissionService;

    @GetMapping("/")
    public String home(Model model) {
        List<Submission> goodSubmissions = submissionService.findGoodSubmissionsWithVideoLinks();
        model.addAttribute("goodSubmissions", goodSubmissions);
        return "home";
    }
}
