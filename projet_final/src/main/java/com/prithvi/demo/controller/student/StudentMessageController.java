package com.prithvi.demo.controller.student;

import com.prithvi.demo.model.Message;
import com.prithvi.demo.model.Professor;
import com.prithvi.demo.model.Student;
import com.prithvi.demo.model.User;
import com.prithvi.demo.service.MessageService;
import com.prithvi.demo.service.ProfessorService;
import com.prithvi.demo.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentMessageController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private ProfessorService professorService;

    // Displays the default chat page with no active conversation
    @GetMapping("/chat")
    public String defaultChat(Model model) {
        User currentUser = getCurrentLoggedUser();
        if (currentUser != null) {
            List<Message> messages = new ArrayList<>();
            List<User> contacts = messageService.findContactsByUser(currentUser.getUsername());
            model.addAttribute("contacts", contacts);
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("messages", messages);
            return "student/chat";
        }
        return "redirect:/login";
    }

    // Get chat history with a specific user
    @GetMapping("/chat/{username}")
    public String viewChat(@PathVariable String username, Model model) {
        User currentUser = getCurrentLoggedUser();
        if (currentUser != null && username != null) {
            List<Message> messages = messageService.findMessagesBetweenUsers(currentUser.getUsername(), username);
            List<User> contacts = messageService.findContactsByUser(currentUser.getUsername());
            model.addAttribute("messages", messages);
            model.addAttribute("contacts", contacts);
            model.addAttribute("receiverUsername", username);
            model.addAttribute("currentUser", currentUser);
            return "student/chat";
        } else {
            return "redirect:/login";
        }
    }

    // Send a new message
    @PostMapping("/sendMessage")
    public String sendMessage(@RequestParam("receiverUsername") String receiverUsername,
            @RequestParam("content") String content, RedirectAttributes redirectAttributes) {
        User sender = getCurrentLoggedUser();
        if (sender != null && receiverUsername != null && !content.trim().isEmpty()) {
            try {
                Message message = new Message();
                message.setContent(content);
                message.setSenderUsername(sender.getUsername());
                message.setReceiverUsername(receiverUsername);
                message.setSentAt(new Date());
                messageService.saveMessage(message);
                redirectAttributes.addFlashAttribute("successMessage", "Message sent successfully!");
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("errorMessage", "Error sending message: " + e.getMessage());
            }
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Message content cannot be empty or receiver not found.");
        }
        return "redirect:/student/chat/" + receiverUsername;
    }

    private User getCurrentLoggedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.User) {
            String username = ((org.springframework.security.core.userdetails.User) authentication.getPrincipal())
                    .getUsername();
            return getUserByUsername(username);
        }
        return null;
    }

    private User getUserByUsername(String username) {
        Student student = studentService.findByUsername(username);
        if (student != null)
            return student;
        return professorService.findByUsername(username);
    }

    private List<User> getAllUsers() {
        List<Student> students = (List<Student>) studentService.findAllStudents();
        List<Professor> professors = (List<Professor>) professorService.findAllProfessors();
        List<User> allUsers = new ArrayList<>(students);
        allUsers.addAll(professors);
        return allUsers;
    }
}
