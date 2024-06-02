package com.prithvi.demo.controller;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Professor;
import com.prithvi.demo.model.Stage;
import com.prithvi.demo.model.Student;
import com.prithvi.demo.service.CourseService;
import com.prithvi.demo.service.ProfessorService;
import com.prithvi.demo.service.StageService;
import com.prithvi.demo.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Controller
public class StageController {

    @Autowired
    CourseService coursService;
    @Autowired
    StageService stageService;
    @Autowired
    ProfessorService professeurService;
    @Autowired
    StudentService etudiantService;

    private Long getIdProfesseurConnecter() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.User) {
            Professor professor = professeurService.findByNomUtilisateur(((org.springframework.security.core.userdetails.User)authentication.getPrincipal()).getUsername());
            return professor.getId();  // Assuming Professor class has getId method
        }
        return null;  // Handle case where professor is not logged in or error in type casting
    }

    private Long getIdEtudiantConnecter() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.User) {
            Student etudiant = etudiantService.findByUsername(((org.springframework.security.core.userdetails.User)authentication.getPrincipal()).getUsername());
            return etudiant.getId();
        }
        return null;
    }

    /* <---------------------------Entreprise Stage--------------------------------> */

    @GetMapping("/formulaireStage")
    public String afficherFormulaireStage(Model model) {
        List<Course> cours = coursService.findAllCourses();

        model.addAttribute("coursList", cours);
        return "formulaireStage";
    }

    @PostMapping("/soumettreStage")
    public String submitStage(@RequestParam("nom_entreprise") String nomEntreprise,
                              @RequestParam("adresse_entreprise") String adresseEntreprise,
                              @RequestParam("cours") Long coursId,
                              @RequestParam("recherche") String recherche,
                              @RequestParam("date_debut") String dateDebut,
                              @RequestParam("date_fin") String dateFin,
                              @RequestParam("email") String email,
                              @RequestParam("cv") MultipartFile cvFile) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date debut, fin;
        try {
            debut = dateFormat.parse(dateDebut);
            fin = dateFormat.parse(dateFin);
        } catch (ParseException e) {
            e.printStackTrace();
            return "redirect:/error";
        }

        // Vérifiez s'il y a un fichier à télécharger
        if (!cvFile.isEmpty()) {
            try {
                // Récupérer le nom d'origine du fichier
                String fileName = StringUtils.cleanPath(cvFile.getOriginalFilename());

                // Construire le chemin de stockage du fichier sur le serveur
                String uploadDir = "src/main/resources/static/uploadsDesStages";
                Path uploadPath = Paths.get(uploadDir);

                // Si le répertoire de stockage n'existe pas, le créer
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                // Enregistrer le fichier sur le serveur
                try (InputStream inputStream = cvFile.getInputStream()) {
                    Path filePath = uploadPath.resolve(fileName);
                    Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    e.printStackTrace();
                    return "redirect:/error";
                }

                // Créer l'objet Stage avec le nom de fichier sauvegardé
                Stage stage = new Stage();
                stage.setNomEntreprise(nomEntreprise);
                stage.setAdresseEntreprise(adresseEntreprise);
                Optional<Course> optionalCours = coursService.findCourseById(coursId);
                if (optionalCours.isPresent()) {
                    Course cours = optionalCours.get();
                    stage.setCours(cours);
                } else {
                    return "redirect:/error";
                }
                stage.setRecherche(recherche);
                stage.setDateDebut(debut);
                stage.setDateFin(fin);
                stage.setEmail(email);
                stage.setCvFileName(fileName);

                // Enregistrer les informations du stage dans la base de données
                stageService.soumettreStage(stage);

            } catch (Exception e) {
                e.printStackTrace();
                return "redirect:/error";
            }
        }

        return "redirect:/";
    }



    /* <---------------------------Professeur Stage--------------------------------> */

    @GetMapping("/professor/viewStages")
    public String afficherStageAuProfesseur(Model model) {
        Long idProfesseurConnecte = getIdProfesseurConnecter();
        if (idProfesseurConnecte != null) {
            List<Course> cours = coursService.findAllCoursesByProfessor(idProfesseurConnecte);
            model.addAttribute("coursList", cours);
        } else {
            return "redirect:/login";
        }
        return "/professor/stageProfesseur";
    }

    @GetMapping("/professor/courseStages")
    public String getCourseStages(@RequestParam("courseId") Long courseId, Model model) {
        List<Stage> stages = stageService.getStagesByCourseId(courseId);
        model.addAttribute("stages", stages);
        return "/professor/overviewStageProfesseur";
    }

    @GetMapping("/professor/detailsStage/{id}")
    public String viewStageDetails(@PathVariable Long id, Model model) {
        Stage stage = stageService.findStageById(id).orElse(null);
        Long idProfesseurConnecter = getIdProfesseurConnecter();

        if (stage != null && stage.getCours().getProfessor().getId().equals(idProfesseurConnecter)) {
            model.addAttribute("stage", stage);

            String cvFileName = stage.getCvFileName();
            model.addAttribute("cvFileName", cvFileName);

            return "professor/detailsStage";
        } else {
            return "redirect:/error";
        }
    }

    @PostMapping("/professor/deleteStage/{id}")
    public String deleteStage(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Long idProfesseurConnecter = getIdProfesseurConnecter();
        Stage stage = stageService.findStageById(id).orElse(null);
        if (idProfesseurConnecter != null && stage != null && stage.getCours().getProfessor().getId().equals(idProfesseurConnecter)) {
            stageService.deleteStage(id);
            redirectAttributes.addFlashAttribute("successMessage", "Stage supprimé avec succès");
        }
        return "redirect:/professor/dashboard";
    }

    @PostMapping("/professor/publierStage/{id}")
    public String publierStage(@PathVariable Long id) {
        Stage stage = stageService.findStageById(id).orElse(null);
        if (stage != null) {

            stage.setPublier(true);

            stageService.save(stage);
        } else {
            return "redirect:/error";
        }
        return "/professor/overviewStageProfesseur";
    }

    private final String uploadDir = "src/main/resources/static/uploadsDesStages/";

    @GetMapping("professor/downloadDocument/{fileName:.+}")
    public ResponseEntity<byte[]> downloadDocument(@PathVariable String fileName) {
        Path filePath = Paths.get(uploadDir, fileName);
        System.out.println("Nom de fichier transmis : " + fileName);


        if (!Files.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        try {
            byte[] fileContent = Files.readAllBytes(filePath);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", fileName);

            return new ResponseEntity<>(fileContent, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }







    /* <---------------------------Étudiant Stage--------------------------------> */


    @GetMapping("/student/viewStages")
    public String getCourseStagesEtudiant(Model model) {
        Long idEtudiantConnecte = getIdEtudiantConnecter();
        if (idEtudiantConnecte != null) {
            List<Course> coursEtudiant = coursService.findCoursesByStudentId(idEtudiantConnecte);
            model.addAttribute("coursList", coursEtudiant);
        } else {
            return "redirect:/login";
        }
        return "/student/stageEtudiant";
    }

    @GetMapping("/student/regarderStagePublier")
    public String regarderStagePublier(@RequestParam("courseId") Long courseId, Model model) {
        List<Stage> stagePublier = stageService.getPublierStagesByCourseId(courseId);
        model.addAttribute("publishedStages", stagePublier);
        return "/student/detailsStageEtudiant";
    }

    @GetMapping("student/downloadDocument/{fileName:.+}")
    public ResponseEntity<byte[]> downloadDocumentEtudiant(@PathVariable String fileName) {
        Path filePath = Paths.get(uploadDir, fileName);
        System.out.println("Nom de fichier transmis : " + fileName);


        if (!Files.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        try {
            byte[] fileContent = Files.readAllBytes(filePath);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", fileName);

            return new ResponseEntity<>(fileContent, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }





}
