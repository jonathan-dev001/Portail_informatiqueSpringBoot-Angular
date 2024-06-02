package com.prithvi.demo.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "stages")
public class Stage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nomEntreprise;

    @Column(nullable = false)
    private String adresseEntreprise;

    @ManyToOne
    @JoinColumn(name = "cours_id", nullable = false)
    private Course cours;

    @Column(nullable = false)
    private String recherche;

    @Column(nullable = false)
    private Date dateDebut;

    @Column(nullable = false)
    private Date dateFin;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String cvFileName;

    @Column(nullable = false)
    private boolean publier;


}

