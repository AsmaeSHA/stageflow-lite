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
import java.time.Instant;

@Entity
public class HistoriqueStatut {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeObjet objetType;

    @Column(nullable = false)
    private Long objetId;

    private String ancienStatut;

    @Column(nullable = false)
    private String nouveauStatut;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Utilisateur auteur;

    @Column(nullable = false)
    private Instant dateHeure;

    @Column(length = 500)
    private String motif;

    protected HistoriqueStatut() {
        // requis par JPA
    }

    public HistoriqueStatut(TypeObjet objetType, Long objetId, String ancienStatut, String nouveauStatut,
                            Utilisateur auteur, Instant dateHeure, String motif) {
        this.objetType = objetType;
        this.objetId = objetId;
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.auteur = auteur;
        this.dateHeure = dateHeure;
        this.motif = motif;
    }

    public Long getId() {
        return id;
    }

    public TypeObjet getObjetType() {
        return objetType;
    }

    public Long getObjetId() {
        return objetId;
    }

    public String getAncienStatut() {
        return ancienStatut;
    }

    public String getNouveauStatut() {
        return nouveauStatut;
    }

    public Utilisateur getAuteur() {
        return auteur;
    }

    public Instant getDateHeure() {
        return dateHeure;
    }

    public String getMotif() {
        return motif;
    }
}
