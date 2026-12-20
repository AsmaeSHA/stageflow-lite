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
import java.util.Collection;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"etudiant_id", "offre_id"}))
public class Candidature {

    private static final int LONGUEUR_MAX_LETTRE = 4000;
    private static final int MAX_ACTIVES = 5;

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

    private Candidature(Utilisateur etudiant, Offre offre, String lettreMotivation) {
        this.etudiant = etudiant;
        this.offre = offre;
        this.lettreMotivation = lettreMotivation;
        this.statut = StatutCandidature.SOUMISE;
    }

    /**
     * Nouvelle candidature, au statut SOUMISE.
     *
     * @param existantes toutes les candidatures de cet étudiant
     * @throws RegleMetierException si une règle de candidature n'est pas respectée
     */
    public static Candidature soumettre(Utilisateur etudiant, Offre offre, String lettreMotivation,
                                        Collection<Candidature> existantes) {
        verifierOffre(etudiant, offre);
        verifierLettre(lettreMotivation);
        verifierCandidaturesExistantes(offre, existantes);
        return new Candidature(etudiant, offre, lettreMotivation);
    }

    private static void verifierOffre(Utilisateur etudiant, Offre offre) {
        if (etudiant.getRole() != Role.ETUDIANT) {
            throw new RegleMetierException("Seul un étudiant peut candidater.");
        }
        if (offre.getStatut() != StatutOffre.PUBLIEE
                || !offre.getFiliereCiblee().getId().equals(etudiant.getFiliere().getId())) {
            throw new RegleMetierException("Cette offre n'est pas ouverte à votre candidature.");
        }
    }

    private static void verifierLettre(String lettre) {
        if (lettre == null || lettre.isBlank()) {
            throw new RegleMetierException("La lettre de motivation est obligatoire");
        }
        if (lettre.length() > LONGUEUR_MAX_LETTRE) {
            throw new RegleMetierException(
                    "La lettre de motivation ne doit pas dépasser " + LONGUEUR_MAX_LETTRE + " caractères");
        }
    }

    private static void verifierCandidaturesExistantes(Offre offre, Collection<Candidature> existantes) {
        if (existantes.stream().anyMatch(c -> c.statut == StatutCandidature.ACCEPTEE)) {
            throw new RegleMetierException(
                    "Vous avez déjà accepté un stage : vous ne pouvez plus candidater.");
        }
        if (existantes.stream().anyMatch(c -> c.offre.getId().equals(offre.getId()))) {
            throw new RegleMetierException("Vous avez déjà candidaté à cette offre.");
        }
        if (existantes.stream().filter(c -> c.statut.estActive()).count() >= MAX_ACTIVES) {
            throw new RegleMetierException(
                    "Vous avez déjà " + MAX_ACTIVES + " candidatures actives (maximum).");
        }
    }

    /** RETENUE → ACCEPTEE, en attribuant un poste de l'offre. */
    public void accepter() {
        if (statut != StatutCandidature.RETENUE) {
            throw new RegleMetierException("Seule une candidature retenue peut être acceptée.");
        }
        offre.attribuerPoste();
        statut = StatutCandidature.ACCEPTEE;
    }

    /** Retrait demandé par l'étudiant. */
    public void retirer() {
        if (!statut.estRetirable()) {
            throw new RegleMetierException("Cette candidature ne peut pas être retirée.");
        }
        statut = StatutCandidature.RETIREE;
    }

    /** Retrait provoqué par l'acceptation d'une autre candidature : toute candidature active. */
    public void retirerAutomatiquement() {
        if (!statut.estActive()) {
            throw new RegleMetierException("Cette candidature n'est plus active.");
        }
        statut = StatutCandidature.RETIREE;
    }

    /** SOUMISE → EN_ETUDE, décidé par le tuteur de l'entreprise de l'offre. */
    public void mettreEnEtude() {
        passer(StatutCandidature.SOUMISE, StatutCandidature.EN_ETUDE,
                "Seule une candidature soumise peut être mise en étude.");
    }

    /** EN_ETUDE → RETENUE ; l'offre n'est pas modifiée (Q-9). */
    public void retenir() {
        passer(StatutCandidature.EN_ETUDE, StatutCandidature.RETENUE,
                "Seule une candidature en étude peut être retenue.");
    }

    /** EN_ETUDE → REFUSEE. */
    public void refuser() {
        passer(StatutCandidature.EN_ETUDE, StatutCandidature.REFUSEE,
                "Seule une candidature en étude peut être refusée.");
    }

    private void passer(StatutCandidature depart, StatutCandidature arrivee, String message) {
        if (statut != depart) {
            throw new RegleMetierException(message);
        }
        statut = arrivee;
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
