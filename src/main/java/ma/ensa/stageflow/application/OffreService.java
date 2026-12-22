package ma.ensa.stageflow.application;

import java.time.Instant;
import java.util.List;
import ma.ensa.stageflow.domaine.Filiere;
import ma.ensa.stageflow.domaine.HistoriqueStatut;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.RegleMetierException;
import ma.ensa.stageflow.domaine.Role;
import ma.ensa.stageflow.domaine.TypeObjet;
import ma.ensa.stageflow.domaine.Utilisateur;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Création, modification et soumission des offres par le tuteur de l'entreprise (EF-03). */
@Service
public class OffreService {

    private final OffreRepository offres;
    private final FiliereRepository filieres;
    private final UtilisateurRepository utilisateurs;
    private final HistoriqueStatutRepository historiques;

    public OffreService(OffreRepository offres, FiliereRepository filieres, UtilisateurRepository utilisateurs,
                        HistoriqueStatutRepository historiques) {
        this.offres = offres;
        this.filieres = filieres;
        this.utilisateurs = utilisateurs;
        this.historiques = historiques;
    }

    @Transactional(readOnly = true)
    public List<OffreVue> lister(String identifiant) {
        Utilisateur tuteur = tuteur(identifiant);
        return offres.findByEntrepriseIdOrderByIdDesc(tuteur.getEntreprise().getId()).stream()
                .map(this::vue)
                .toList();
    }

    @Transactional(readOnly = true)
    public OffreVue consulter(Long id, String identifiant) {
        return vue(offreDeSonEntreprise(id, tuteur(identifiant)));
    }

    @Transactional(readOnly = true)
    public List<FiliereVue> filieresDisponibles() {
        return filieres.findAll().stream().map(FiliereVue::de).toList();
    }

    @Transactional
    public OffreVue creer(SaisieOffre saisie, String identifiant) {
        return enregistrerNouvelle(saisie, identifiant);
    }

    /** Sans date limite. */
    @Transactional
    public OffreVue creer(String titre, String description, Long idFiliere, Integer dureeSemaines, String lieu,
                          Integer nombrePostes, String identifiant) {
        return enregistrerNouvelle(
                new SaisieOffre(titre, description, idFiliere, dureeSemaines, lieu, nombrePostes, null),
                identifiant);
    }

    @Transactional
    public void modifier(Long id, SaisieOffre saisie, String identifiant) {
        appliquerModification(id, saisie, identifiant);
    }

    /** Sans date limite : une date existante est vidée. */
    @Transactional
    public void modifier(Long id, String titre, String description, Long idFiliere, Integer dureeSemaines,
                         String lieu, Integer nombrePostes, String identifiant) {
        appliquerModification(id,
                new SaisieOffre(titre, description, idFiliere, dureeSemaines, lieu, nombrePostes, null),
                identifiant);
    }

    @Transactional
    public void soumettre(Long id, String identifiant) {
        Utilisateur auteur = tuteur(identifiant);
        Offre offre = offreDeSonEntreprise(id, auteur);
        String ancien = offre.getStatut().name();
        offre.soumettre();
        historiser(offre, ancien, auteur);
    }

    private OffreVue enregistrerNouvelle(SaisieOffre saisie, String identifiant) {
        Utilisateur auteur = tuteur(identifiant);
        Offre offre = Offre.creer(saisie.titre(), saisie.description(), filiere(saisie.idFiliere()),
                saisie.dureeSemaines(), saisie.lieu(), saisie.nombrePostes(), auteur.getEntreprise());
        offre.fixerDateLimite(saisie.dateLimiteCandidature());
        offres.save(offre);
        historiser(offre, null, auteur);
        return vue(offre);
    }

    private void appliquerModification(Long id, SaisieOffre saisie, String identifiant) {
        Offre offre = offreDeSonEntreprise(id, tuteur(identifiant));
        offre.modifier(saisie.titre(), saisie.description(), filiere(saisie.idFiliere()), saisie.dureeSemaines(),
                saisie.lieu(), saisie.nombrePostes());
        offre.fixerDateLimite(saisie.dateLimiteCandidature());
    }

    private void historiser(Offre offre, String ancienStatut, Utilisateur auteur) {
        historiques.save(new HistoriqueStatut(TypeObjet.OFFRE, offre.getId(), ancienStatut,
                offre.getStatut().name(), auteur, Instant.now(), null));
    }

    private OffreVue vue(Offre offre) {
        String motif = historiques
                .findFirstByObjetTypeAndObjetIdAndMotifIsNotNullOrderByDateHeureDesc(TypeObjet.OFFRE, offre.getId())
                .map(HistoriqueStatut::getMotif)
                .orElse(null);
        return OffreVue.de(offre, motif);
    }

    private Filiere filiere(Long idFiliere) {
        return filieres.findById(idFiliere == null ? -1L : idFiliere)
                .orElseThrow(() -> new RegleMetierException("La filière ciblée n'existe pas."));
    }

    /** L'utilisateur vient de la session ; seul un tuteur rattaché à une entreprise est accepté. */
    private Utilisateur tuteur(String identifiant) {
        return utilisateurs.findByIdentifiant(identifiant)
                .filter(u -> u.getRole() == Role.TUTEUR)
                .orElseThrow(() -> new AccessDeniedException("Compte inconnu ou sans rôle de tuteur"));
    }

    private Offre offreDeSonEntreprise(Long id, Utilisateur tuteur) {
        Offre offre = offres.findById(id).orElseThrow(() -> new OffreIntrouvableException(id));
        if (!offre.getEntreprise().getId().equals(tuteur.getEntreprise().getId())) {
            throw new AccessDeniedException("Offre d'une autre entreprise");
        }
        return offre;
    }
}
