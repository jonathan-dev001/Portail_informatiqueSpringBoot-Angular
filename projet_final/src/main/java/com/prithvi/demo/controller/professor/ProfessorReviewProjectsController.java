package com.prithvi.demo.controller.professor;

import com.prithvi.demo.model.Document;
import com.prithvi.demo.model.Project;
import com.prithvi.demo.model.Student;
import com.prithvi.demo.model.Submission;
import com.prithvi.demo.service.*;
import com.prithvi.demo.util.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Date;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/professor")
public class ProfessorReviewProjectsController {

    @Autowired
    private CourseService courseService;
    @Autowired
    private ProjectService projectService;
    @Autowired
    private ProfessorService professorService;
    @Autowired
    private SubmissionService submissionService;
    @Autowired
    private FileService fileService;
    @Autowired
    private DocumentService documentService;

    @GetMapping("/reviewProjects")
    public String showReviewProjects(Model model) {
        model.addAttribute("courses", courseService.findAllCoursesByProfessor(getLoggedInProfessorId()));
        model.addAttribute("projects", Collections.emptyList()); // Ajouter une liste vide par défaut
        return "professor/reviewProjects";
    }

    @PostMapping("/reviewProjects/selectCourse")
    public String selectCourse(@RequestParam Long courseId, Model model) {
        model.addAttribute("courses", courseService.findAllCoursesByProfessor(getLoggedInProfessorId()));
        List<Project> projects = projectService.findProjectsByCourseId(courseId);
        model.addAttribute("selectedCourseId", courseId);
        model.addAttribute("projects", projects);
        return "professor/reviewProjects";
    }

    @PostMapping("/reviewProjects/selectCourseProject")
    public String selectCourseProject(@RequestParam Long courseId, @RequestParam(required = false) Long projectId, Model model) {
        model.addAttribute("courses", courseService.findAllCoursesByProfessor(getLoggedInProfessorId()));
        List<Project> projects = projectService.findProjectsByCourseId(courseId);
        model.addAttribute("selectedCourseId", courseId);
        model.addAttribute("projects", projects);

        if (projectId != null) {
            projectService.findProjectById(projectId).ifPresent(project -> {
                model.addAttribute("selectedProject", project);
                model.addAttribute("submissions", submissionService.findSubmissionsByProjectId(projectId));
            });
        }

        return "professor/reviewProjects";
    }

    @PostMapping("/createProject")
    public String createProject(@RequestParam Long courseId, @RequestParam String projectTitle,
            @RequestParam String description, @RequestParam Date deadline,
            @RequestParam("files") List<MultipartFile> files, RedirectAttributes redirectAttributes) {
        try {
            Project newProject = projectService.createProject(courseId, projectTitle, description, deadline, files);
            redirectAttributes.addFlashAttribute("successMessage", "Project created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error creating project: " + e.getMessage());
        }
        return "redirect:/professor/reviewProjects";
    }

    @PostMapping("/submitGrades/{projectId}")
    public String submitGrades(@PathVariable Long projectId, @RequestParam List<Long> submissionIds,
            @RequestParam List<String> grades, RedirectAttributes redirectAttributes) {
        try {
            if (projectId != null && submissionIds != null && !submissionIds.isEmpty() && grades != null
                    && !grades.isEmpty()) {
                submissionService.submitGrades(projectId, submissionIds, grades);
                redirectAttributes.addFlashAttribute("successMessage", "Grades submitted successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error submitting grades: " + e.getMessage());
        }
        return "redirect:/professor/reviewProjects";
    }


    @GetMapping("/projects/{courseId}")
    public ResponseEntity<List<Project>> getProjectsByCourse(@PathVariable Long courseId) {
        List<Project> projects = projectService.findProjectsByCourseId(courseId);
        projects.forEach(project -> System.out.println("Project in controller: " + project));
        return ResponseEntity.ok(projects);
    }


    @GetMapping("/projectDetails/{projectId}")
    @ResponseBody
    public ResponseEntity<?> getProjectDetails(@PathVariable Long projectId) {
        return projectService.findProjectById(projectId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


    @PostMapping("/uploadDocumentToProject/{projectId}")
    public String uploadDocumentToProject(@PathVariable Long projectId, @RequestParam("file") MultipartFile file,
                                          RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "File is empty.");
            return "redirect:/professor/reviewProjects";
        }
        return projectService.findProjectById(projectId).map(project -> {
            try {
                // Utiliser uniquement le chemin relatif à partir de "projects"
                String subDir = "projects";
                fileService.saveFile(file, subDir, String.valueOf(projectId), null, project);
                redirectAttributes.addFlashAttribute("successMessage", "Document uploaded successfully!");
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("errorMessage", "Error uploading file: " + e.getMessage());
            }
            return "redirect:/professor/reviewProjects";
        }).orElse("redirect:/professor/reviewProjects");
    }


    @GetMapping("/deleteProjectDocument/{projectId}/{documentId}")
    public String deleteDocument(@PathVariable Long projectId, @PathVariable Long documentId,
                                 RedirectAttributes redirectAttributes) throws Exception {
        Document document = documentService.getDocument(documentId).orElse(null);
        if (document != null) {
            // Construire le chemin absolu à partir du chemin stocké dans la base de données
            String subDir = "projects";
            Path baseDir = Paths.get("C:/Users/patel/Desktop/projet_final/projet_final/src/main/resources/static");
            Path filePath = baseDir.resolve(document.getFilePath()).toAbsolutePath();

            // Récupérer le nom du fichier à partir du chemin complet
            String fileName = filePath.getFileName().toString();

            // Construire le chemin du répertoire du projet
            Path projectPath = baseDir.resolve(Paths.get(subDir, String.valueOf(projectId)));

            // Utiliser le service de fichier pour supprimer le fichier
            fileService.deleteFile(fileName, projectPath, documentId);
            redirectAttributes.addFlashAttribute("successMessage", "Document deleted successfully!");
            System.out.println("REUSSI");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Document not found.");
            System.out.println("ECHEC");
        }
        return "redirect:/professor/reviewProjects";
    }



    @GetMapping("/students/{courseId}")
    public ResponseEntity<List<Student>> getStudentsInCourse(@PathVariable Long courseId) {
        List<Student> students = courseService.findCourseById(courseId).orElse(null).getStudents();
        return ResponseEntity.ok(students);
    }

    @PostMapping("/toggleGoodSubmission/{submissionId}")
    public ResponseEntity<Void> toggleGoodSubmission(@PathVariable Long submissionId) {
        submissionService.toggleGoodSubmission(submissionId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/submissions/{projectId}")
    public ResponseEntity<List<Submission>> getSubmissionsByProject(@PathVariable Long projectId) {
        List<Submission> submissions = submissionService.findSubmissionsByProjectId(projectId);
        return ResponseEntity.ok(submissions);
    }

    private Long getLoggedInProfessorId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null
                && authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.User
                        ? professorService.findByUsername(
                                ((org.springframework.security.core.userdetails.User) authentication.getPrincipal())
                                        .getUsername())
                                .getId()
                        : null;
    }

}
