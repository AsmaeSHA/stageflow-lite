package ma.ensa.stageflow.application;

import java.time.Instant;
import java.util.List;
import java.util.function.Consumer;
import ma.ensa.stageflow.domaine.Candidature;
import ma.ensa.stageflow.domaine.HistoriqueStatut;
import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.domaine.TypeObjet;
import ma.ensa.stageflow.domaine.Utilisateur;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Traitement des candidatures reçues par le tuteur de l'entreprise de l'offre (EF-07). */
@Service
public class ServiceTraitementCandidature {

    private final CandidatureRepository candidatures;
    private final UtilisateurRepository utilisateurs;
    private final HistoriqueStatutRepository historiques;

    public ServiceTraitementCandidature(CandidatureRepository candidatures, UtilisateurRepository utilisateurs,
                                        HistoriqueStatutRepository historiques) {
        this.candidatures = candidatures;
        this.utilisateurs = utilisateurs;
        this.historiques = historiques;
    }

    @Transactional(readOnly = true)
    public List<CandidatureRecue> lister(String identifiant) {
        Long idEntreprise = tuteur(identifiant).getEntreprise().getId();
        return candidatures.findByOffreEntrepriseIdOrderById(idEntreprise).stream()
                .map(candidature -> CandidatureRecue.de(candidature, historiqueDe(candidature)))
                .toList();
    }

    @Transactional(readOnly = true)
    public CandidatureRecue consulter(Long id, String identifiant) {
        Candidature candidature = candidatureDeSonEntreprise(id, tuteur(identifiant));
        return CandidatureRecue.de(candidature, historiqueDe(candidature));
    }

    @Transactional
    public void mettreEnEtude(Long id, String identifiant) {
        changerStatut(id, identifiant, Candidature::mettreEnEtude);
    }

    @Transactional
    public void retenir(Long id, String identifiant) {
        changerStatut(id, identifiant, Candidature::retenir);
    }

    @Transactional
    public void refuser(Long id, String identifiant) {
        changerStatut(id, identifiant, Candidature::refuser);
    }

    /** Entreprise, transition puis historique, dans la transaction de l'appelant. */
    private void changerStatut(Long id, String identifiant, Consumer<Candidature> transition) {
        Utilisateur auteur = tuteur(identifiant);
        Candidature candidature = candidatureDeSonEntreprise(id, auteur);
        StatutCandidature ancien = candidature.getStatut();
        transition.accept(candidature);
        historiques.save(new HistoriqueStatut(TypeObjet.CANDIDATURE, candidature.getId(), ancien.name(),
                candidature.getStatut().name(), auteur, Instant.now(), null));
    }

    private List<HistoriqueStatut> historiqueDe(Candidature candidature) {
        return historiques.findByObjetTypeAndObjetIdOrderByDateHeureAscIdAsc(TypeObjet.CANDIDATURE,
                candidature.getId());
    }

    private Utilisateur tuteur(String identifiant) {
        Utilisateur utilisateur = utilisateurs.findByIdentifiant(identifiant)
                .orElseThrow(() -> new AccessDeniedException("Compte inconnu"));
        if (utilisateur.getEntreprise() == null) {
            throw new AccessDeniedException("Compte sans entreprise");
        }
        return utilisateur;
    }

    private Candidature candidatureDeSonEntreprise(Long id, Utilisateur tuteur) {
        Candidature candidature = candidatures.findById(id).orElseThrow(() -> new CandidatureIntrouvableException(id));
        if (!candidature.getOffre().getEntreprise().getId().equals(tuteur.getEntreprise().getId())) {
            throw new AccessDeniedException("Candidature reçue par une autre entreprise");
        }
        return candidature;
    }
}
