package com.prithvi.demo.service;

import com.prithvi.demo.model.Message;
import com.prithvi.demo.model.Professor;
import com.prithvi.demo.model.Student;
import com.prithvi.demo.model.User;
import com.prithvi.demo.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;
    @Autowired
    private StudentService studentService;
    @Autowired
    private ProfessorService professorService;

    public List<Message> findMessagesBySenderUsername(String username) {
        return messageRepository.findMessagesBySenderUsername(username);
    }

    public List<Message> findMessagesBetweenUsers(String senderUsername, String receiverUsername) {
        return messageRepository.findMessagesBetweenUsers(senderUsername, receiverUsername);
    }

    public Message saveMessage(Message message) {
        return messageRepository.save(message);
    }

    public List<User> findContactsByUser(String username) {
        List<String> usernames = messageRepository.findContactUsernames(username);
        List<User> contacts = new ArrayList();
        for (String contactUsername : usernames) {
            Student student = studentService.findByUsername(contactUsername);
            if (student != null) {
                contacts.add(student);
            } else {
                Professor professor = professorService.findByUsername(contactUsername);
                if (professor != null) {
                    contacts.add(professor);
                }
            }
        }
        return contacts;
    }
}
