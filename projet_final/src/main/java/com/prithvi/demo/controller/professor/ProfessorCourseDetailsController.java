package com.prithvi.demo.controller.professor;

import com.prithvi.demo.model.Comment;
import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Professor;
import com.prithvi.demo.service.CommentService;
import com.prithvi.demo.service.CourseService;
import com.prithvi.demo.service.ProfessorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/professor")
public class ProfessorCourseDetailsController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private ProfessorService professorService;

    @GetMapping("/courseDetails/{courseId}")
    public String courseDetails(@PathVariable Long courseId, Model model) {
        Course course = courseService.findCourseById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        List<Comment> comments = commentService.findCommentsByCourseId(courseId);
        model.addAttribute("course", course);
        model.addAttribute("comments", comments);
        return "professor/courseDetails";
    }

    @PostMapping("/courseDetails/{courseId}/addComment")
    public String addComment(@PathVariable Long courseId, @RequestParam String content) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Professor professor = professorService.findByUsername(authentication.getName());

        Comment comment = new Comment();
        comment.setContent(content);
        comment.setCourse(
                courseService.findCourseById(courseId).orElseThrow(() -> new RuntimeException("Course not found")));
        comment.setProfessor(professor);
        commentService.saveComment(comment);

        return "redirect:/professor/courseDetails/" + courseId;
    }
}
