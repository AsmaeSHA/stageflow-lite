package ma.ensa.stageflow.application;

import java.time.Instant;
import java.util.List;
import java.util.function.Consumer;
import ma.ensa.stageflow.domaine.HistoriqueStatut;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.domaine.TypeObjet;
import ma.ensa.stageflow.domaine.Utilisateur;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Validation des offres par le responsable de la filière ciblée (EF-04). */
@Service
public class ServiceValidationOffre {

    private final OffreRepository offres;
    private final UtilisateurRepository utilisateurs;
    private final HistoriqueStatutRepository historiques;

    public ServiceValidationOffre(OffreRepository offres, UtilisateurRepository utilisateurs,
                                  HistoriqueStatutRepository historiques) {
        this.offres = offres;
        this.utilisateurs = utilisateurs;
        this.historiques = historiques;
    }

    @Transactional(readOnly = true)
    public List<OffreAValider> lister(String identifiant) {
        Long idFiliere = responsable(identifiant).getFiliere().getId();
        return offres.findByFiliereCibleeIdAndStatutOrderById(idFiliere, StatutOffre.SOUMISE).stream()
                .map(OffreAValider::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public OffreAValider consulter(Long id, String identifiant) {
        return OffreAValider.de(offreDeSaFiliere(id, responsable(identifiant)));
    }

    @Transactional
    public void publier(Long id, String identifiant) {
        changerStatut(id, identifiant, Offre::publier, null);
    }

    @Transactional
    public void refuser(Long id, String motif, String identifiant) {
        changerStatut(id, identifiant, offre -> offre.refuser(motif), motif);
    }

    /** Filière, transition puis historique, dans la transaction de l'appelant. */
    private void changerStatut(Long id, String identifiant, Consumer<Offre> transition, String motif) {
        Utilisateur auteur = responsable(identifiant);
        Offre offre = offreDeSaFiliere(id, auteur);
        StatutOffre ancien = offre.getStatut();
        transition.accept(offre);
        historiques.save(new HistoriqueStatut(TypeObjet.OFFRE, offre.getId(), ancien.name(),
                offre.getStatut().name(), auteur, Instant.now(), motif));
    }

    private Utilisateur responsable(String identifiant) {
        return utilisateurs.findByIdentifiant(identifiant)
                .orElseThrow(() -> new AccessDeniedException("Compte inconnu"));
    }

    private Offre offreDeSaFiliere(Long id, Utilisateur responsable) {
        Offre offre = offres.findById(id).orElseThrow(() -> new OffreIntrouvableException(id));
        if (!offre.getFiliereCiblee().getId().equals(responsable.getFiliere().getId())) {
            throw new AccessDeniedException("Offre d'une autre filière");
        }
        return offre;
    }
}
