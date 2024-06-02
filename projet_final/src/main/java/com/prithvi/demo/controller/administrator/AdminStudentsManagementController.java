package com.prithvi.demo.controller.administrator;

import java.util.Optional;

import com.prithvi.demo.model.Student;
import com.prithvi.demo.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminStudentsManagementController {

    @Autowired
    private StudentService studentService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/students")
    public String listStudents(Model model) {
        Iterable<Student> students = studentService.findAllStudents();
        model.addAttribute("students", students);
        return "administrator/students";
    }

    @GetMapping("/deleteStudent/{id}")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        studentService.deleteStudent(id);
        redirectAttributes.addFlashAttribute("successMessage", "Étudiant supprimé avec succès");
        return "redirect:/admin/students";
    }

    @PostMapping("/changePasswordStudent")
    public String changePassword(Long studentId, String newPassword, RedirectAttributes redirectAttributes) {
        Optional<Student> studentOptional = studentService.findStudentById(studentId);
        if (studentOptional.isPresent()) {
            Student student = studentOptional.get();
            student.setPassword(passwordEncoder.encode(newPassword));
            studentService.saveStudent(student);
            redirectAttributes.addFlashAttribute("successMessage",
                    student.getUsername() + " Password successfully changed.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Student not found.");
        }
        return "redirect:/admin/students";
    }

    @GetMapping("/toggleStudentStatus/{id}")
    public String toggleStudentStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Student> studentOptional = studentService.findStudentById(id);
        if (studentOptional.isPresent()) {
            Student student = studentOptional.get();
            student.setActive(!student.getActive()); // Toggle the active status
            studentService.saveStudent(student);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Status changé avec succès pour " + student.getUsername());
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Étudiant pas trouvé");
        }
        return "redirect:/admin/students";
    }

}
