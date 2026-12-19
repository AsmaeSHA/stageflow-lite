package fr.stageflow.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"offre_id", "etudiant_id"}))
public class Candidature {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Offre offre;

    @ManyToOne(optional = false)
    private Utilisateur etudiant;

    @Column(nullable = false, length = 4000)
    private String lettreMotivation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutCandidature statut = StatutCandidature.SOUMISE;

    private LocalDateTime dateCreation = LocalDateTime.now();

    @Version
    private Long version;

    protected Candidature() {
    }

    public Candidature(Offre offre, Utilisateur etudiant, String lettreMotivation) {
        this.offre = offre;
        this.etudiant = etudiant;
        this.lettreMotivation = lettreMotivation;
    }

    public Long getId() { return id; }
    public Offre getOffre() { return offre; }
    public Utilisateur getEtudiant() { return etudiant; }
    public String getLettreMotivation() { return lettreMotivation; }
    public StatutCandidature getStatut() { return statut; }
    public void setStatut(StatutCandidature statut) { this.statut = statut; }
    public LocalDateTime getDateCreation() { return dateCreation; }
}
