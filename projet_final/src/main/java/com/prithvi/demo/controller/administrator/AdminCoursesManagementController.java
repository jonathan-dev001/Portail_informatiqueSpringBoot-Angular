package com.prithvi.demo.controller.administrator;

import com.prithvi.demo.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.hibernate.Hibernate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminCoursesManagementController {

    @Autowired
    private CourseService courseService;

    @GetMapping("/courses")
    public String listCourses(Model model) {
        Iterable<Course> courses = courseService.findAllCourses();
        courses.forEach(course -> Hibernate.initialize(course.getProfessor())); // Initialize lazy-loaded data
        model.addAttribute("courses", courses);
        return "administrator/courses";
    }

    @GetMapping("/deleteCourse/{id}")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        courseService.deleteCourse(id);
        redirectAttributes.addFlashAttribute("successMessage", "Course successfully deleted.");
        return "redirect:/admin/courses";
    }

    // Method for redirecting to the course edit page
    @GetMapping("/editCourse/{id}")
    public String editCourse(@PathVariable Long id, Model model) {
        Course course = courseService.findCourseById(id).orElse(null);
        if (course != null) {
            model.addAttribute("course", course);
            return "admin/editCourse"; // Assuming there's a Thymeleaf template for editing
        }
        return "redirect:/admin/courses";
    }
}
