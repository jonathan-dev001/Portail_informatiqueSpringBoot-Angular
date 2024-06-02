package com.prithvi.demo.controller;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Jury;
import com.prithvi.demo.model.Moniteur;
import com.prithvi.demo.repository.MoniteurRepository;
import com.prithvi.demo.service.CourseService;
import com.prithvi.demo.service.JuryService;
import com.prithvi.demo.service.MoniteurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("professor")
public class ProfessorAncienEtudiantController {

    @Autowired
    private CourseService coursService;

    @Autowired
    private MoniteurService moniteurService;

    @Autowired
    private MoniteurRepository moniteurRepository;

    @Autowired
    private JuryService juryService;

    @GetMapping("/ancienEtudiant")
    public String afficherFormulaireAncienEtudiantt(Model model) {
        List<Course> coursList = coursService.findAllCourses();
        model.addAttribute("coursList", coursList);
        return "professor/ancienEtudiantProfesseur";
    }

    @GetMapping("/ancienEtudiantListe")
    public String afficherListeAnciensEtudiants(@RequestParam Long courseId, Model model) {
        Optional<Course> selectedCoursOpt = coursService.findCourseById(courseId);
        if (selectedCoursOpt.isPresent()) {
            Course selectedCours = selectedCoursOpt.get();
            List<Moniteur> moniteurs = moniteurService.findByCours(selectedCours);
            List<Jury> jurys = juryService.findByCours(selectedCours);

            model.addAttribute("moniteurs", moniteurs);
            model.addAttribute("jurys", jurys);
            model.addAttribute("cours", selectedCours);
        } else {
            // Handle the case where the course is not found
            return "redirect:/professor/ancienEtudiant?error";
        }

        return "professor/ancienEtudiantListe";
    }

    @PostMapping("/publishMoniteur/{id}")
    public String publishMoniteur(@PathVariable("id") Long id) {
        Moniteur moniteur = moniteurRepository.findById(id).orElse(null);
        if (moniteur != null) {
            moniteur.setPublie(true);
            moniteurRepository.save(moniteur);
        }
        return "redirect:/professor/ancienEtudiantListe?courseId=" + moniteur.getCours().getId();
    }

}
