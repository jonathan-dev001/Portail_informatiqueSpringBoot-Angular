package com.prithvi.demo.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "submissions")
public class Submission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date submissionDate = new Date();

    @OneToOne
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @Column
    private Float grade;

    @Column
    private Boolean isGoodSubmission = false;

    @Column(columnDefinition = "TEXT")
    private String videoLink;

    @Column(columnDefinition = "TEXT")
    private String commentaire;
}
