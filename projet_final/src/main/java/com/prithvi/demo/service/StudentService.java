package com.prithvi.demo.service;

import com.prithvi.demo.model.Student;
import com.prithvi.demo.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Transactional
    public Student saveStudent(Student student) {
        return studentRepository.save(student);
    }

    public Optional<Student> findStudentById(Long id) {
        return studentRepository.findById(id);
    }

    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }

    public Iterable<Student> findAllStudents() {
        return studentRepository.findAll();
    }

    public Student findByUsername(String username) {
        return studentRepository.findByUsername(username);
    }

    public boolean existsByUsername(String username) {
        return studentRepository.existsByUsernameAndActive(username, true);
    }

    public boolean existsByEmail(String email) {
        return studentRepository.existsByEmailAndActive(email, true);
    }

    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Student student = studentRepository.findByUsername(username);
        if (student == null) {
            throw new UsernameNotFoundException("Student not found: " + username);
        }
        return new User(student.getUsername(), student.getPassword(), true, true, true, true,
                AuthorityUtils.createAuthorityList("ROLE_STUDENT"));
    }

    public void saveAll(List<Student> students) {
        students.forEach(s -> this.studentRepository.save(s));
    }
}
