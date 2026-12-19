package com.stageflow.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "utilisateur")
@Getter @Setter @NoArgsConstructor
public class Utilisateur {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String identifiant;
    @Column(nullable = false)
    private String motDePasseHash;
    @Column(nullable = false)
    private String nomComplet;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Role role;
    /** Renseignée pour un étudiant ou un responsable. */
    @ManyToOne
    private Filiere filiere;
    /** Renseignée pour un tuteur. */
    @ManyToOne
    private Entreprise entreprise;
}
