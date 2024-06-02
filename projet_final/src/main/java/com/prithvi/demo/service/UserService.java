package com.prithvi.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private StudentService studentService;

    @Autowired
    private ProfessorService professorService;

    @Autowired
    private AdministratorService administratorService;

    public Boolean isUsernameAlreadyUsed(String username) {
        if (administratorService.existsByUsername(username)) {
            return true;
        } else if (professorService.existsByUsername(username)) {
            return true;
        } else if (studentService.existsByUsername(username)) {
            return true;
        }
        return false;
    }
}
