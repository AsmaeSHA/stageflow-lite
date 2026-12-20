package ma.ensa.stageflow.domaine;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"etudiant_id", "offre_id"}))
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Utilisateur etudiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Offre offre;

    @Column(nullable = false, length = 4000)
    private String lettreMotivation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutCandidature statut;

    protected Candidature() {
        // requis par JPA
    }

    public Long getId() {
        return id;
    }

    public Utilisateur getEtudiant() {
        return etudiant;
    }

    public Offre getOffre() {
        return offre;
    }

    public String getLettreMotivation() {
        return lettreMotivation;
    }

    public StatutCandidature getStatut() {
        return statut;
    }
}
