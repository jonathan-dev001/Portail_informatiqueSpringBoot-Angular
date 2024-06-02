package com.prithvi.demo.controller.student;

import com.prithvi.demo.model.Document;
import com.prithvi.demo.model.Project;
import com.prithvi.demo.model.Student;
import com.prithvi.demo.model.Submission;
import com.prithvi.demo.service.ProjectService;
import com.prithvi.demo.service.StudentService;
import com.prithvi.demo.service.SubmissionService;
import com.prithvi.demo.util.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/student")
public class StudentProjectsController {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private SubmissionService submissionService;

    @Autowired
    private FileService fileService;

    private static final Path BASE_PATH = Paths.get("src/main/resources/static/submissions");

    @GetMapping("/upcomingProjects")
    public String listUpcomingProjects(Model model) {
        Student student = getCurrentLoggedStudent();
        if (student != null) {
            List<Project> projects = projectService.findProjectsForStudent(student.getId());
            Map<Long, Boolean> projectSubmissionStatus = projects.stream()
                    .collect(Collectors.toMap(
                            Project::getId,
                            project -> project.getSubmissions().stream()
                                    .anyMatch(submission -> submission.getStudent().getId().equals(student.getId()))));

            model.addAttribute("projects", projects);
            model.addAttribute("submissionStatus", projectSubmissionStatus);
        } else {
            model.addAttribute("error", "Unable to fetch student details");
        }
        return "student/upcomingProjects"; // Path to the Thymeleaf template
    }

    @PostMapping("/uploadSubmission/{projectId}")
    public String uploadSubmission(@PathVariable Long projectId,
                                   @RequestParam(value = "videoLink", required = false) String videoLink,
                                   @RequestParam("document") MultipartFile file,
                                   RedirectAttributes redirectAttributes, Model model) {
        Student student = getCurrentLoggedStudent();
        if (student == null) {
            model.addAttribute("errorMessage", "No student logged in.");
            return "student/upcomingProjects";
        }

        if (file.isEmpty()) {
            model.addAttribute("errorMessage", "No file provided.");
            return "student/upcomingProjects";
        }

        try {
            Project project = projectService.findProjectById(projectId).orElse(null);
            if (project == null) {
                model.addAttribute("errorMessage", "Project does not exist.");
                return "student/upcomingProjects";
            }

            // Utiliser uniquement le chemin relatif à partir de "submissions"
            String subDir = "submissions";
            Document document = fileService.saveFile(file, subDir, String.valueOf(projectId), null, null);

            Submission submission = new Submission();
            submission.setProject(project);
            submission.setVideoLink(videoLink);
            submission.setStudent(student);
            submission.setDocument(document);
            submissionService.saveSubmission(submission);

            redirectAttributes.addFlashAttribute("successMessage", "Submission uploaded successfully!");
            return "redirect:/student/upcomingProjects";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error uploading submission: " + e.getMessage());
            return "student/upcomingProjects";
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
