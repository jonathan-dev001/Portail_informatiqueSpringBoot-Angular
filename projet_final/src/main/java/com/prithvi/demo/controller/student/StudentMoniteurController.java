package com.prithvi.demo.controller.student;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Moniteur;
import com.prithvi.demo.model.Student;
import com.prithvi.demo.repository.CourseRepository;
import com.prithvi.demo.service.CourseService;
import com.prithvi.demo.service.MoniteurService;
import com.prithvi.demo.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentMoniteurController {

    @Autowired
    MoniteurService moniteurService;
    @Autowired
    StudentService studentService;
    @Autowired
    CourseService courseService;
    @Autowired
    CourseRepository courseRepository;

    @GetMapping("/moniteurs")
    public String viewMoniteurs(Authentication authentication, Model model) {
        Long idEtudiantConnecte = getIdEtudiantConnecte(authentication);
        if (idEtudiantConnecte != null) {
            List<Course> coursEtudiant = courseService.findCoursesByStudentId(idEtudiantConnecte);
            model.addAttribute("coursList", coursEtudiant);
        }
        return "student/monitors";
    }

    @GetMapping("/moniteurs/liste")
    public String viewMoniteursListe(@RequestParam("courseId") Long courseId, Model model) {
        Course selectedCourse = courseRepository.findById(courseId).orElse(null);
        if (selectedCourse == null) {
            return "redirect:/student/moniteurs";
        }

        List<Moniteur> moniteurs = moniteurService.findByCours(selectedCourse);
        model.addAttribute("moniteurs", moniteurs);
        model.addAttribute("cours", selectedCourse);
        return "student/moniteurListe";
    }

    private Long getIdEtudiantConnecte(Authentication authentication) {
        String username = authentication.getName();
        Student student = studentService.findByUsername(username);
        return student != null ? student.getId() : null;
    }
}
