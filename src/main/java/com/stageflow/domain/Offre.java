package com.stageflow.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter @Setter @NoArgsConstructor
public class Offre {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String titre;
    @Column(nullable = false, length = 4000)
    private String description;
    @ManyToOne(optional = false)
    private Filiere filiere;
    @ManyToOne(optional = false)
    private Entreprise entreprise;
    @ManyToOne(optional = false)
    private Utilisateur auteur;
    private int dureeSemaines;
    @Column(nullable = false)
    private String lieu;
    private int nombrePostes;
    private int postesAttribues;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private StatutOffre statut = StatutOffre.BROUILLON;
    @Column(length = 1000)
    private String motifRefus;

    /** Date limite de candidature (incluse) ; null = pas de limite. */
    private LocalDate dateLimite;

    public boolean estExpiree() { return estExpiree(LocalDate.now()); }

    public boolean estExpiree(LocalDate aujourdhui) { return dateLimite != null && aujourdhui.isAfter(dateLimite); }

    public int postesRestants() { return nombrePostes - postesAttribues; }
}
