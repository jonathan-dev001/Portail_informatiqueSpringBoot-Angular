package com.prithvi.demo.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
@Table(name = "professors")
public class Professor extends User {

    @Column(nullable = false)
    private String department;

    @Column(nullable = false)
    private String title;

    @OneToMany(mappedBy = "professor", cascade = CascadeType.ALL)
    private List<Course> courses;

    @Override
    public String toString() {
        return "Professor{id}";
    }
}
