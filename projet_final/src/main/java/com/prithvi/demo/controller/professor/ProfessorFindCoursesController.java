package com.prithvi.demo.controller.professor;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/professor")
public class ProfessorFindCoursesController {

    @Autowired
    private CourseService courseService;

    @GetMapping("/findCourse")
    public String listCourses(Model model) {
        List<Course> courses = courseService.findAllCourses();
        model.addAttribute("courses", courses);
        return "professor/findCourse";
    }
}
