package com.prithvi.demo.service;

import com.prithvi.demo.model.Professor;
import com.prithvi.demo.repository.ProfessorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ProfessorService {

    @Autowired
    private ProfessorRepository professorRepository;
    @Autowired
    private CourseService courseService;

    @Transactional
    public Professor saveProfessor(Professor professor) {
        return professorRepository.save(professor);
    }

    public Optional<Professor> findProfessorById(Long id) {
        return professorRepository.findById(id);
    }

    public void deleteProfessor(Long id) {
        findProfessorById(id).orElse(null).getCourses().forEach(c -> courseService.deleteCourse(c.getId()));
        professorRepository.deleteById(id);
    }

    public Iterable<Professor> findAllProfessors() {
        return professorRepository.findAll();
    }

    public Professor findByUsername(String username) {
        return professorRepository.findByUsername(username);
    }

    public boolean existsByUsername(String username) {
        return professorRepository.existsByUsernameAndActive(username, true);
    }

    public boolean existsByEmail(String email) {
        return professorRepository.existsByEmailAndActive(email, true);
    }

    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Professor professor = professorRepository.findByUsername(username);
        if (professor == null) {
            throw new UsernameNotFoundException("Professor not found: " + username);
        }
        return new User(professor.getUsername(), professor.getPassword(), true, true, true, true,
                AuthorityUtils.createAuthorityList("ROLE_PROFESSOR"));
    }

    public Professor findByNomUtilisateur(String username) {
        return professorRepository.findByUsername(username);
    }
}
