package com.stageflow.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** RG-02 : trace de chaque changement de statut (qui, quand, ancien et nouveau statut). */
@Entity
@Getter @Setter @NoArgsConstructor
public class HistoriqueStatut {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TypeEntite typeEntite;
    @Column(nullable = false)
    private Long entiteId;
    /** Null pour la création initiale. */
    private String ancienStatut;
    @Column(nullable = false)
    private String nouveauStatut;
    @Column(nullable = false)
    private String acteur;
    @Column(nullable = false)
    private LocalDateTime date = LocalDateTime.now();
}
