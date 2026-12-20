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
import jakarta.persistence.Version;

@Entity
public class Offre {

    private static final int LONGUEUR_MAX_MOTIF = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(nullable = false, length = 4000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Filiere filiereCiblee;

    @Column(nullable = false)
    private Integer dureeSemaines;

    @Column(nullable = false, length = 100)
    private String lieu;

    @Column(nullable = false)
    private Integer nombrePostes;

    @Column(nullable = false)
    private Integer postesAttribues;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Entreprise entreprise;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutOffre statut;

    @Version
    @Column(nullable = false)
    private Long version;

    protected Offre() {
        // requis par JPA
    }

    public void publier() {
        exigerSoumise();
        statut = StatutOffre.PUBLIEE;
    }

    /** Ramène l'offre en brouillon ; le motif est conservé dans l'historique par l'appelant. */
    public void refuser(String motif) {
        exigerSoumise();
        if (motif == null || motif.isBlank()) {
            throw new RegleMetierException("Le motif est obligatoire");
        }
        if (motif.length() > LONGUEUR_MAX_MOTIF) {
            throw new RegleMetierException(
                    "Le motif ne doit pas dépasser " + LONGUEUR_MAX_MOTIF + " caractères");
        }
        statut = StatutOffre.BROUILLON;
    }

    private void exigerSoumise() {
        if (statut != StatutOffre.SOUMISE) {
            throw new RegleMetierException("Action impossible : cette offre n'est pas soumise.");
        }
    }

    public Long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public Filiere getFiliereCiblee() {
        return filiereCiblee;
    }

    public Integer getDureeSemaines() {
        return dureeSemaines;
    }

    public String getLieu() {
        return lieu;
    }

    public Integer getNombrePostes() {
        return nombrePostes;
    }

    public Integer getPostesAttribues() {
        return postesAttribues;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public StatutOffre getStatut() {
        return statut;
    }

    public Long getVersion() {
        return version;
    }
}
