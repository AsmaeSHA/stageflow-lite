package com.stageflow.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"offre_id", "etudiant_id"}))
@Getter @Setter @NoArgsConstructor
public class Candidature {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Offre offre;
    @ManyToOne(optional = false)
    private Utilisateur etudiant;
    @Column(nullable = false, length = 4000)
    private String lettreMotivation;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private StatutCandidature statut = StatutCandidature.SOUMISE;
    private LocalDateTime dateCreation = LocalDateTime.now();
}
