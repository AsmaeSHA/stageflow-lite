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
import java.time.LocalDate;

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

    /** Dernier jour où l'on peut candidater ; vide : pas de limite. */
    private LocalDate dateLimiteCandidature;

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

    /**
     * Attribue un poste à un étudiant ; l'offre devient pourvue au dernier. L'historique est écrit par l'appelant.
     *
     * @throws RegleMetierException si aucun poste n'est disponible ou si l'offre n'est pas publiée
     */
    public void attribuerPoste() {
        if (postesAttribues >= nombrePostes) {
            throw new RegleMetierException("Cette offre n'a plus de poste disponible.");
        }
        if (statut != StatutOffre.PUBLIEE) {
            throw new RegleMetierException("Aucun poste ne peut être attribué : cette offre n'est pas publiée.");
        }
        postesAttribues = postesAttribues + 1;
        if (postesAttribues.equals(nombrePostes)) {
            statut = StatutOffre.POURVUE;
        }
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

    /** Nouvelle offre : toujours en brouillon, sans poste attribué, rattachée à l'entreprise du tuteur. */
    public static Offre creer(String titre, String description, Filiere filiereCiblee, Integer dureeSemaines,
                              String lieu, Integer nombrePostes, Entreprise entreprise) {
        if (entreprise == null) {
            throw new RegleMetierException("L'entreprise est obligatoire.");
        }
        Offre offre = new Offre();
        offre.appliquerSaisie(titre, description, filiereCiblee, dureeSemaines, lieu, nombrePostes);
        offre.entreprise = entreprise;
        offre.postesAttribues = 0;
        offre.statut = StatutOffre.BROUILLON;
        return offre;
    }

    /** Modifie les six champs saisis ; seul un brouillon est modifiable (Q-8). */
    public void modifier(String titre, String description, Filiere filiereCiblee, Integer dureeSemaines,
                         String lieu, Integer nombrePostes) {
        exigerBrouillon();
        appliquerSaisie(titre, description, filiereCiblee, dureeSemaines, lieu, nombrePostes);
    }

    /** Fixe ou vide la date limite de candidature ; seul un brouillon est modifiable (Q-25). */
    public void fixerDateLimite(LocalDate dateLimite) {
        exigerBrouillon();
        dateLimiteCandidature = dateLimite;
    }

    /** Vrai à partir du lendemain de la date limite (Q-22). */
    public boolean dateLimiteDepassee(LocalDate jour) {
        return dateLimiteCandidature != null && jour.isAfter(dateLimiteCandidature);
    }

    public LocalDate getDateLimiteCandidature() {
        return dateLimiteCandidature;
    }

    /** BROUILLON → SOUMISE ; l'historique est écrit par l'appelant. */
    public void soumettre() {
        exigerBrouillon();
        statut = StatutOffre.SOUMISE;
    }

    private void exigerBrouillon() {
        if (statut != StatutOffre.BROUILLON) {
            throw new RegleMetierException("Action impossible : cette offre n'est plus un brouillon.");
        }
    }

    /** Vérifie tous les champs avant d'en modifier un : en cas d'erreur, l'offre reste inchangée. */
    private void appliquerSaisie(String titreSaisi, String descriptionSaisie, Filiere filiere, Integer duree,
                                 String lieuSaisi, Integer postes) {
        exigerTexte(titreSaisi, 150, "Le titre");
        exigerTexte(descriptionSaisie, 4000, "La description");
        exigerTexte(lieuSaisi, 100, "Le lieu");
        if (filiere == null) {
            throw new RegleMetierException("La filière ciblée est obligatoire.");
        }
        exigerAuMoinsUn(duree, "La durée");
        exigerAuMoinsUn(postes, "Le nombre de postes");
        this.titre = titreSaisi;
        this.description = descriptionSaisie;
        this.filiereCiblee = filiere;
        this.dureeSemaines = duree;
        this.lieu = lieuSaisi;
        this.nombrePostes = postes;
    }

    private static void exigerTexte(String valeur, int longueurMax, String nom) {
        if (valeur == null || valeur.isBlank()) {
            throw new RegleMetierException(nom + " est obligatoire.");
        }
        if (valeur.length() > longueurMax) {
            throw new RegleMetierException(nom + " ne doit pas dépasser " + longueurMax + " caractères.");
        }
    }

    private static void exigerAuMoinsUn(Integer valeur, String nom) {
        if (valeur == null || valeur < 1) {
            throw new RegleMetierException(nom + " doit être d'au moins 1.");
        }
    }
}
