package com.prithvi.demo.controller.student;

import com.prithvi.demo.model.Comment;
import com.prithvi.demo.model.Project;
import com.prithvi.demo.model.Student;
import com.prithvi.demo.model.Submission;
import com.prithvi.demo.service.CommentService;
import com.prithvi.demo.service.ProjectService;
import com.prithvi.demo.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/student")
public class StudentProjectDetailsController {

    @Autowired
    private ProjectService projectService;
    
    @Autowired
    private CommentService commentService;

    @Autowired
    private StudentService studentService;

    @GetMapping("/projectDetails/{projectId}")
    public String projectDetails(@PathVariable Long projectId, Model model) {
        Project project = projectService.findProjectById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        Student loggedStudent = getCurrentLoggedStudent();
        List<Student> students = project.getCourse().getStudents();
        List<Submission> submissions = project.getSubmissions();
        List<Comment> comments = commentService.findCommentsByProjectId(projectId);

        Map<Long, Submission> submissionMap = submissions.stream()
                .collect(Collectors.toMap(sub -> sub.getStudent().getId(), sub -> sub));

        model.addAttribute("project", project);
        model.addAttribute("students", students);
        model.addAttribute("loggedStudent", loggedStudent);
        model.addAttribute("submissions", submissionMap);
        model.addAttribute("comments", comments);
        return "student/projectDetails";
    }

    @PostMapping("/projectDetails/{projectId}/addComment")
    public String addComment(@PathVariable Long projectId, @RequestParam("content") String content) {
        Project project = projectService.findProjectById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        Comment comment = new Comment();
        comment.setContent(content);
        comment.setProject(project);

        // Assuming we have a method to get the currently logged-in student
        comment.setStudent(getCurrentLoggedStudent());

        commentService.saveComment(comment);

        return "redirect:/student/projectDetails/" + projectId;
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
