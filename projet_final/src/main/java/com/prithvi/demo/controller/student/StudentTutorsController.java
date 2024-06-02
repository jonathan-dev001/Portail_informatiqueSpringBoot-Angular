package com.prithvi.demo.controller.student;

import com.prithvi.demo.model.Student;
import com.prithvi.demo.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Controller
@RequestMapping("/student")
public class StudentTutorsController {

    @Autowired
    private StudentService studentService;

    @GetMapping("/tutors")
    public String showTutors(Model model) {
        Iterable<Student> allStudents = studentService.findAllStudents();
        List<Student> tutors = StreamSupport.stream(allStudents.spliterator(), false)
                .filter(Student::isTutor)
                .collect(Collectors.toList());

        model.addAttribute("tutors", tutors);
        return "student/tutors";
    }
}
