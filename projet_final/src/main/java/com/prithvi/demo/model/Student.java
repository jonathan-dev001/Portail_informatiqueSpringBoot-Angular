package com.prithvi.demo.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "students")
public class Student extends User {

    @Column(nullable = false)
    private String program;

    @Column(nullable = false)
    private int year;

    @ManyToMany
    @JoinTable(name = "student_courses", joinColumns = @JoinColumn(name = "student_id"), inverseJoinColumns = @JoinColumn(name = "course_id"))
    private List<Course> courses;

    @Column(name = "is_tutor")
    boolean tutor = false;

    @ManyToMany
    @JoinTable(name = "tutor_courses", joinColumns = @JoinColumn(name = "student_id"), inverseJoinColumns = @JoinColumn(name = "course_id"))
    private List<Course> tutorCourses = new ArrayList<>();

    @Column(name = "is_monitor")
    private boolean monitor = false;

    @ManyToMany
    @JoinTable(name = "monitor_courses", joinColumns = @JoinColumn(name = "student_id"), inverseJoinColumns = @JoinColumn(name = "course_id"))
    private List<Course> monitorCourses = new ArrayList<>();
}
