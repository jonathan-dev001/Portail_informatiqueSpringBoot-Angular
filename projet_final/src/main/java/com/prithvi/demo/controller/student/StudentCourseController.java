package com.prithvi.demo.controller.student;

import com.prithvi.demo.model.Comment;
import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Student;
import com.prithvi.demo.service.CommentService;
import com.prithvi.demo.service.CourseService;
import com.prithvi.demo.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentCourseController {

    @Autowired
    private CourseService courseService;
    
    @Autowired
    private CommentService commentService;

    @Autowired
    private StudentService studentService;

    @GetMapping("/courseDetails/{courseId}")
    public String courseDetails(@PathVariable Long courseId, Model model) {
        Course course = courseService.findCourseById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        List<Comment> comments = commentService.findCommentsByCourseId(courseId);

        model.addAttribute("course", course);
        model.addAttribute("comments", comments);
        return "student/courseDetails";
    }
    
    @PostMapping("/courseDetails/{courseId}/addComment")
    public String addComment(@PathVariable Long courseId, @RequestParam("content") String content) {
        Course course = courseService.findCourseById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        Comment comment = new Comment();
        comment.setContent(content);
        comment.setCourse(course);

        // Assuming we have a method to get the currently logged-in student
        comment.setStudent(getCurrentLoggedStudent());

        commentService.saveComment(comment);

        return "redirect:/student/courseDetails/" + courseId;
    }
    
    private Student getCurrentLoggedStudent() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.User) {
            String username = ((org.springframework.security.core.userdetails.User) authentication.getPrincipal())
                    .getUsername();
            return studentService.findByUsername(username); // Ensure you have a method to find students by username
        }
        return null;
    }
}
