package com.prithvi.demo.service;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Project;
import com.prithvi.demo.model.Student;
import com.prithvi.demo.repository.ProjectRepository;
import com.prithvi.demo.util.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private StudentService studentRepository;
    @Autowired
    private CourseService courseService;
    @Autowired
    private FileService fileService;

    private static final Path BASE_PATH = Paths.get("src/main/resources/static/projects");

    @Transactional
    public Project saveProject(Project project) {
        return projectRepository.save(project);
    }

    public Project createProject(Long courseId, String title, String description, Date deadline,
                                 List<MultipartFile> files) throws Exception {
        Course course = courseService.findCourseById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(description);
        project.setDeadline(deadline);
        project.setCourse(course);

        // Save project first to ensure it has an ID for document linkage
        project = projectRepository.save(project);

        // Handle document uploads
        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                String subDir = "projects";
                fileService.saveFile(file, subDir, String.valueOf(project.getId()), null, project);
            }
        }

        return project;
    }


    public List<Project> findAllProjects() {
        return projectRepository.findAll();
    }

    public List<Project> findProjectsByCourseId(Long courseId) {
        return projectRepository.findByCourseId(courseId);
    }

    public Optional<Project> findProjectById(Long projectId) {
        Optional<Project> project = projectRepository.findById(projectId);
        project.ifPresent(value -> System.out.println("Project details in service: " + value));
        return project;
    }

    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }

    public List<Project> findProjectsForStudent(Long studentId) {
        // Fetch all courses for the student
        List<Course> courses = studentRepository.findStudentById(studentId)
                .map(Student::getCourses)
                .orElse(Collections.emptyList());

        // Collect all projects from these courses
        return courses.stream()
                .flatMap(course -> course.getProjects().stream())
                .distinct() // Ensure projects are not repeated if they appear in multiple courses
                .map(project -> {
                    boolean isSubmitted = project.getSubmissions().stream()
                            .anyMatch(submission -> submission.getStudent().getId().equals(studentId));
                    return project;
                })
                .collect(Collectors.toList());
    }
}
