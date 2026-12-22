package ma.ensa.stageflow.application;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import ma.ensa.stageflow.domaine.Candidature;
import ma.ensa.stageflow.domaine.HistoriqueStatut;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.domaine.TypeObjet;
import ma.ensa.stageflow.domaine.Utilisateur;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Candidatures d'un étudiant : dépôt (EF-06, RG-03), acceptation et retrait (EF-08, EF-09). */
@Service
public class ServiceCandidature {

    private static final int LONGUEUR_MAX_MOT_CLE = 150;
    private static final int LONGUEUR_MAX_LIEU = 100;

    private final OffreRepository offres;
    private final CandidatureRepository candidatures;
    private final UtilisateurRepository utilisateurs;
    private final HistoriqueStatutRepository historiques;
    private final Clock horloge;

    public ServiceCandidature(OffreRepository offres, CandidatureRepository candidatures,
                              UtilisateurRepository utilisateurs, HistoriqueStatutRepository historiques,
                              Clock horloge) {
        this.offres = offres;
        this.candidatures = candidatures;
        this.utilisateurs = utilisateurs;
        this.historiques = historiques;
        this.horloge = horloge;
    }

    @Transactional(readOnly = true)
    public List<OffreOuverte> listerOffres(String identifiant) {
        return listerOffres(identifiant, null, null);
    }

    /** Offres publiées de la filière de l'étudiant, à date limite non dépassée, filtrées par mot-clé (titre, description) et par lieu (EF-05). */
    @Transactional(readOnly = true)
    public List<OffreOuverte> listerOffres(String identifiant, String motCle, String lieu) {
        Long idFiliere = etudiant(identifiant).getFiliere().getId();
        return offres.rechercherPubliees(idFiliere, motif(motCle, LONGUEUR_MAX_MOT_CLE),
                        motif(lieu, LONGUEUR_MAX_LIEU), aujourdhui()).stream()
                .map(OffreOuverte::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public OffreOuverte consulter(Long idOffre, String identifiant) {
        return OffreOuverte.de(offreOuverte(idOffre, etudiant(identifiant)));
    }

    @Transactional
    public void candidater(Long idOffre, String lettre, String identifiant) {
        // Verrou avant de lire ses candidatures : la limite tient face à deux envois simultanés
        Utilisateur etudiant = etudiantVerrouille(identifiant);
        Offre offre = offreOuverte(idOffre, etudiant);
        Candidature candidature = candidatures.save(Candidature.soumettre(etudiant, offre, lettre,
                candidatures.findByEtudiantIdOrderById(etudiant.getId())));
        historiser(TypeObjet.CANDIDATURE, candidature.getId(), null, candidature.getStatut().name(), etudiant);
    }

    @Transactional(readOnly = true)
    public CandidatureDeposee consulterCandidature(Long idCandidature, String identifiant) {
        return CandidatureDeposee.de(saCandidature(idCandidature, etudiant(identifiant)));
    }

    /**
     * Accepte une candidature retenue : les autres candidatures actives sont retirées et un poste est attribué.
     * Tout est appliqué ou annulé ensemble (EF-08).
     */
    @Transactional
    public void accepter(Long idCandidature, String identifiant) {
        Utilisateur etudiant = etudiantVerrouille(identifiant);
        Candidature acceptee = saCandidature(idCandidature, etudiant);
        Offre offre = acceptee.getOffre();
        StatutOffre ancienStatutOffre = offre.getStatut();

        changerStatut(acceptee, Candidature::accepter, etudiant);
        candidatures.findByEtudiantIdOrderById(etudiant.getId()).stream()
                .filter(autre -> autre.getStatut().estActive())
                .forEach(autre -> changerStatut(autre, Candidature::retirerAutomatiquement, etudiant));
        if (offre.getStatut() != ancienStatutOffre) {
            historiser(TypeObjet.OFFRE, offre.getId(), ancienStatutOffre.name(), offre.getStatut().name(),
                    etudiant);
        }
    }

    @Transactional
    public void retirer(Long idCandidature, String identifiant) {
        Utilisateur etudiant = etudiantVerrouille(identifiant);
        changerStatut(saCandidature(idCandidature, etudiant), Candidature::retirer, etudiant);
    }

    @Transactional(readOnly = true)
    public List<CandidatureDeposee> mesCandidatures(String identifiant) {
        return candidatures.findByEtudiantIdOrderById(etudiant(identifiant).getId()).stream()
                .map(CandidatureDeposee::de)
                .toList();
    }

    private Utilisateur etudiant(String identifiant) {
        return utilisateurs.findByIdentifiant(identifiant).orElseThrow(ServiceCandidature::compteInconnu);
    }

    /** Verrou sur l'étudiant : ses candidatures ne changent pas pendant qu'on les lit. */
    private Utilisateur etudiantVerrouille(String identifiant) {
        return utilisateurs.findAvecVerrouByIdentifiant(identifiant)
                .orElseThrow(ServiceCandidature::compteInconnu);
    }

    /** Refuse l'accès à la candidature d'un autre étudiant. */
    private Candidature saCandidature(Long idCandidature, Utilisateur etudiant) {
        Candidature candidature = candidatures.findById(idCandidature)
                .orElseThrow(() -> new CandidatureIntrouvableException(idCandidature));
        if (!candidature.getEtudiant().getId().equals(etudiant.getId())) {
            throw new AccessDeniedException("Candidature d'un autre étudiant");
        }
        return candidature;
    }

    /** Transition puis historique, dans la transaction de l'appelant. */
    private void changerStatut(Candidature candidature, Consumer<Candidature> transition, Utilisateur auteur) {
        String ancien = candidature.getStatut().name();
        transition.accept(candidature);
        historiser(TypeObjet.CANDIDATURE, candidature.getId(), ancien, candidature.getStatut().name(), auteur);
    }

    private void historiser(TypeObjet type, Long id, String ancien, String nouveau, Utilisateur auteur) {
        historiques.save(new HistoriqueStatut(type, id, ancien, nouveau, auteur, Instant.now(), null));
    }

    private static AccessDeniedException compteInconnu() {
        return new AccessDeniedException("Compte inconnu");
    }

    private LocalDate aujourdhui() {
        return LocalDate.now(horloge);
    }

    /**
     * Refuse l'accès à une offre d'une autre filière, qui n'est pas publiée ou dont la date limite est dépassée.
     * La date est vérifiée en dernier : elle n'est révélée qu'à un étudiant qui aurait eu accès à l'offre.
     */
    private Offre offreOuverte(Long idOffre, Utilisateur etudiant) {
        Offre offre = offres.findById(idOffre).orElseThrow(() -> new OffreIntrouvableException(idOffre));
        if (offre.getStatut() != StatutOffre.PUBLIEE
                || !offre.getFiliereCiblee().getId().equals(etudiant.getFiliere().getId())) {
            throw new AccessDeniedException("Offre non ouverte à cet étudiant");
        }
        if (offre.dateLimiteDepassee(aujourdhui())) {
            throw new DateLimiteDepasseeException();
        }
        return offre;
    }

    /** Motif LIKE « contient » : critère rogné, tronqué, caractères spéciaux échappés ; « % » s'il est vide. */
    private static String motif(String critere, int longueurMax) {
        String texte = critere == null ? "" : critere.strip();
        if (texte.length() > longueurMax) {
            texte = texte.substring(0, longueurMax);
        }
        String echappe = texte.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + echappe + "%";
    }
}
