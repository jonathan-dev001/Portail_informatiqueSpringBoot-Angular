package com.prithvi.demo.controller;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Jury;
import com.prithvi.demo.model.Moniteur;
import com.prithvi.demo.service.CourseService;
import com.prithvi.demo.service.JuryService;
import com.prithvi.demo.service.MoniteurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
public class AncienEtudiantController {

    @Autowired
    private CourseService coursService;

    @Autowired
    private MoniteurService moniteurService;

    @Autowired
    private JuryService juryService;

    @GetMapping("/formulaireAncienEtudiant")
    public String afficherFormulaireAncienEtudiant(Model model) {
        List<Course> coursList = coursService.findAllCourses();
        model.addAttribute("coursList", coursList);
        return "/formulaireAncienEtudiant";
    }

    @PostMapping("/inscriptionAncienEtudiant")
    public String inscriptionAncienEtudiant(@RequestParam String nom, @RequestParam String prenom,
                                            @RequestParam String email, @RequestParam Long cours,
                                            @RequestParam(required = false) Boolean jury) {
        Optional<Course> selectedCoursOpt = coursService.findCourseById(cours);
        if (selectedCoursOpt.isPresent()) {
            Course selectedCours = selectedCoursOpt.get();

            Moniteur moniteur = new Moniteur();
            moniteur.setNom(nom);
            moniteur.setPrenom(prenom);
            moniteur.setEmail(email);
            moniteur.setCours(selectedCours);
            moniteurService.saveMoniteur(moniteur);

            if (jury != null && jury) {
                Jury juryMember = new Jury();
                juryMember.setNom(nom);
                juryMember.setPrenom(prenom);
                juryMember.setEmail(email);
                juryMember.setCours(selectedCours);
                juryService.saveJury(juryMember);
            }
        } else {
            // Handle the case where the course is not found
            return "redirect:/";
        }

        return "redirect:/";
    }
}
