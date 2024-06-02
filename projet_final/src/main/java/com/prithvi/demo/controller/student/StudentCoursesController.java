package com.prithvi.demo.controller.student;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Student;
import com.prithvi.demo.service.CourseService;
import com.prithvi.demo.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/student")
public class StudentCoursesController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private StudentService studentService;

    // Displays courses the student is currently enrolled in
    @GetMapping("/enrolledCourses")
    public String listEnrolledCourses(Model model) {
        Student student = getCurrentLoggedStudent();
        if (student != null) {
            List<Course> enrolledCourses = student.getCourses(); // Directly access the courses from the student
            model.addAttribute("enrolledCourses", enrolledCourses);
        } else {
            model.addAttribute("error", "Unable to fetch student details");
        }
        return "student/enrolledCourses"; // Path to the Thymeleaf template for enrolled courses
    }

    // Displays all available courses for application with enrollment status
    @GetMapping("/availableCourses")
    public String listAvailableCourses(Model model) {
        Student student = getCurrentLoggedStudent();
        List<Course> allCourses = courseService.findAllCourses();
        List<Course> enrolledCourses = student != null ? student.getCourses() : Collections.emptyList();

        List<Map<String, Object>> courseDetails = allCourses.stream().map(course -> {
            Map<String, Object> details = new HashMap<>();
            details.put("course", course);
            details.put("enrolled", enrolledCourses.contains(course));
            return details;
        }).collect(Collectors.toList());

        model.addAttribute("courseDetails", courseDetails);
        return "student/availableCourses";
    }

    // Handle applying to a course
    @PostMapping("/applyCourse")
    public String applyCourse(@RequestParam Long courseId, RedirectAttributes redirectAttributes) {
        Student student = getCurrentLoggedStudent();
        if (student != null && courseId != null) {
            courseService.applyToCourse(student.getId(), courseId);
            redirectAttributes.addFlashAttribute("successMessage", "Successfully applied to the course!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to apply to the course.");
        }
        return "redirect:/student/availableCourses";
    }

    // Handle withdrawing from a course
    @PostMapping("/withdrawCourse")
    public String withdrawCourse(@RequestParam Long courseId, RedirectAttributes redirectAttributes) {
        Student student = getCurrentLoggedStudent();
        if (student != null && courseId != null) {
            courseService.withdrawFromCourse(student.getId(), courseId);
            redirectAttributes.addFlashAttribute("successMessage", "Successfully withdrawn from the course!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to withdraw from the course.");
        }
        return "redirect:/student/availableCourses";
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
