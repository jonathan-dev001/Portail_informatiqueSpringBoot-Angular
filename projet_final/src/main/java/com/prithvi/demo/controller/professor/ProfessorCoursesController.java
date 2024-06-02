package com.prithvi.demo.controller.professor;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Document;
import com.prithvi.demo.model.Professor;
import com.prithvi.demo.service.CourseService;
import com.prithvi.demo.service.DocumentService;
import com.prithvi.demo.service.ProfessorService;
import com.prithvi.demo.util.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/professor")
public class ProfessorCoursesController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private ProfessorService professorService;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private FileService fileService;

    private static final Path BASE_PATH = Paths.get("/static/courses");

    private Long getLoggedInProfessorId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.User) {
            Professor professor = professorService.findByUsername(
                    ((org.springframework.security.core.userdetails.User) authentication.getPrincipal()).getUsername());
            return professor.getId(); // Assuming Professor class has getId method
        }
        return null; // Handle case where professor is not logged in or error in type casting
    }

    @GetMapping("/courses")
    public String listCourses(Model model) {
        Long professorId = getLoggedInProfessorId();
        if (professorId != null) {
            List<Course> courses = courseService.findAllCoursesByProfessor(professorId);
            model.addAttribute("courses", courses);
        }
        return "professor/courses";
    }

    @GetMapping("/addCourse")
    public String showAddCourseForm(Model model) {
        model.addAttribute("course", new Course());
        return "professor/addCourse";
    }

    @PostMapping("/addCourse")
    public String addCourse(@ModelAttribute Course course) {
        Long professorId = getLoggedInProfessorId();
        if (professorId != null) {
            Optional<Professor> professorOptional = professorService.findProfessorById(professorId);
            professorOptional.ifPresent(course::setProfessor);
            if (professorOptional.isPresent()) {
                courseService.saveCourse(course);
            }
        }
        return "redirect:/professor/courses";
    }

    @GetMapping("/overviewCourse/{id}")
    public String showCourseOverview(@PathVariable Long id, Model model) {
        Course course = courseService.findCourseById(id).orElse(null);
        if (course != null && course.getProfessor().getId().equals(getLoggedInProfessorId())) {
            model.addAttribute("course", course);
            List<Document> documents = documentService.findDocumentsByCourseId(course.getId());
            model.addAttribute("documents", documents); // Assuming you have a method to get documents
            return "professor/courseOverview";
        }
        return "redirect:/professor/courses"; // Redirect if not authorized or course not found
    }

    @GetMapping("/editCourse/{id}")
    public String showEditCourseForm(@PathVariable Long id, Model model) {
        Course course = courseService.findCourseById(id).orElse(null);
        if (course != null && course.getProfessor().getId().equals(getLoggedInProfessorId())) {
            model.addAttribute("course", course);
            return "professor/addCourse";
        }
        return "redirect:/professor/courses"; // Redirect to courses if not authorized or course not found
    }

    @PostMapping("/editCourse/{id}")
    public String editCourse(@PathVariable Long id, @ModelAttribute Course courseDetails) {
        Course course = courseService.findCourseById(id).orElse(null);
        if (course != null && course.getProfessor().getId().equals(getLoggedInProfessorId())) {
            course.setName(courseDetails.getName());
            course.setDescription(courseDetails.getDescription());
            courseService.saveCourse(course);
            return "redirect:/professor/courses";
        }
        return "redirect:/professor/courses";
    }

    @GetMapping("/deleteCourse/{id}")
    public String deleteCourse(@PathVariable Long id) {
        Course course = courseService.findCourseById(id).orElse(null);
        if (course != null && course.getProfessor().getId().equals(getLoggedInProfessorId())) {
            courseService.deleteCourse(id);
        }
        return "redirect:/professor/courses";
    }

    @PostMapping("/uploadDocument/{courseId}")
    public String uploadDocument(@PathVariable Long courseId, @RequestParam("file") MultipartFile file,
                                 RedirectAttributes redirectAttributes) {
        Course course = courseService.findCourseById(courseId).orElse(null);
        if (course != null && course.getProfessor().getId().equals(getLoggedInProfessorId()) && !file.isEmpty()) {
            try {
                String subDir = "courses";
                fileService.saveFile(file, subDir, String.valueOf(courseId), course, null);
                redirectAttributes.addFlashAttribute("message", "File uploaded successfully!");
            } catch (Exception e) {
                // Log de l'exception
                System.out.println("Erreur lors de l'upload du fichier : " + e.getMessage());
                redirectAttributes.addFlashAttribute("message", "File upload failed: " + e.getMessage());
            }
        } else {
            // Log si le cours n'est pas trouvé ou le fichier est vide
            System.out.println("Impossible de télécharger le fichier. Course non trouvée ou fichier vide.");
        }
        return "redirect:/professor/overviewCourse/" + courseId;
    }






    @GetMapping("/deleteCourseDocument/{courseId}/{documentId}")
    public String deleteDocument(@PathVariable Long courseId, @PathVariable Long documentId,
                                 RedirectAttributes redirectAttributes) {
        Course course = courseService.findCourseById(courseId).orElse(null);
        Document document = documentService.getDocument(documentId).orElse(null);
        if (course != null && document != null && course.getProfessor().getId().equals(getLoggedInProfessorId())) {
            try {
                Path coursePath = BASE_PATH.resolve(String.valueOf(courseId));
                String filePath = document.getFilePath();
                String fileName = Paths.get(filePath).getFileName().toString();
                System.out.println("Nom du fichier : " + fileName);
                fileService.deleteFile(fileName, coursePath, documentId);
                redirectAttributes.addFlashAttribute("message", "File deleted successfully!");
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("message", "File deletion failed: " + e.getMessage());
            }
        }
        return "redirect:/professor/overviewCourse/" + courseId;
    }

}
