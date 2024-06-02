package com.prithvi.demo.service;

import com.prithvi.demo.model.Course;
import com.prithvi.demo.model.Student;
import com.prithvi.demo.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private StudentService studentService;

    @Transactional
    public Course saveCourse(Course course) {
        return courseRepository.save(course);
    }

    public List<Course> findAllCourses() {
        return courseRepository.findAll();
    }

    public List<Course> findAllCoursesByProfessor(Long professorId) {
        return courseRepository.findByProfessorId(professorId);
    }

    public Optional<Course> findCourseById(Long id) {
        return courseRepository.findById(id);
    }

    @Transactional
    public void deleteCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalStateException("Course not found with id " + courseId));

        for (Student student : course.getStudents()) {
            student.getCourses().remove(course);
        }
        studentService.saveAll(course.getStudents());

        course.getStudents().clear();
        courseRepository.save(course);

        courseRepository.deleteById(courseId);
    }

    @Transactional
    public boolean applyToCourse(Long studentId, Long courseId) {
        Optional<Student> student = studentService.findStudentById(studentId);
        Optional<Course> course = courseRepository.findById(courseId);
        if (student.isPresent() && course.isPresent()) {
            course.get().getStudents().add(student.get());
            student.get().getCourses().add(course.get());
            courseRepository.save(course.get());
            studentService.saveStudent(student.get());
            return true;
        }
        return false;
    }

    @Transactional
    public boolean withdrawFromCourse(Long studentId, Long courseId) {
        Optional<Student> student = studentService.findStudentById(studentId);
        Optional<Course> course = courseRepository.findById(courseId);
        if (student.isPresent() && course.isPresent() && student.get().getCourses().contains(course.get())) {
            course.get().getStudents().remove(student.get());
            student.get().getCourses().remove(course.get());
            courseRepository.save(course.get());
            studentService.saveStudent(student.get());
            return true;
        }
        return false;
    }

    public List<Course> findAllById(List<Long> ids) {
        return courseRepository.findAllById(ids);
    }

    public List<Course> findCoursesByStudentId(Long studentId) {

        return courseRepository.findByStudentsId(studentId);
    }
}
