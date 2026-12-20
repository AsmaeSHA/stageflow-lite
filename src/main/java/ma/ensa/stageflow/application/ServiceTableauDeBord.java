package ma.ensa.stageflow.application;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import ma.ensa.stageflow.domaine.Filiere;
import ma.ensa.stageflow.domaine.Role;
import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.domaine.Utilisateur;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Tableau de bord du responsable de filière (EF-10) : lecture seule, calculé à chaque appel (Q-20). */
@Service
public class ServiceTableauDeBord {

    private final UtilisateurRepository utilisateurs;
    private final FiliereRepository filieres;
    private final OffreRepository offres;
    private final CandidatureRepository candidatures;

    public ServiceTableauDeBord(UtilisateurRepository utilisateurs, FiliereRepository filieres,
                                OffreRepository offres, CandidatureRepository candidatures) {
        this.utilisateurs = utilisateurs;
        this.filieres = filieres;
        this.offres = offres;
        this.candidatures = candidatures;
    }

    /**
     * Rôle, existence de la filière, puis appartenance : un responsable ne consulte que sa filière.
     *
     * @throws AccessDeniedException si l'utilisateur n'est pas un responsable ou si la filière n'est pas la sienne
     * @throws FiliereIntrouvableException si la filière n'existe pas
     */
    @Transactional(readOnly = true)
    public TableauDeBord consulter(Long idFiliere, String identifiant) {
        Utilisateur responsable = responsable(identifiant);
        Filiere filiere = filieres.findById(idFiliere).orElseThrow(() -> new FiliereIntrouvableException(idFiliere));
        if (!filiere.getId().equals(responsable.getFiliere().getId())) {
            throw new AccessDeniedException("Tableau de bord d'une autre filière");
        }
        return new TableauDeBord(filiere.getCode(), filiere.getNom(),
                compter(StatutOffre.class, offres.compterParStatut(idFiliere)),
                compter(StatutCandidature.class, candidatures.compterParStatutPourFiliere(idFiliere)),
                utilisateurs.countByFiliereIdAndRole(idFiliere, Role.ETUDIANT),
                candidatures.compterEtudiantsAyantAccepte(idFiliere));
    }

    @Transactional(readOnly = true)
    public Long idFiliereDe(String identifiant) {
        return responsable(identifiant).getFiliere().getId();
    }

    private Utilisateur responsable(String identifiant) {
        Utilisateur utilisateur = utilisateurs.findByIdentifiant(identifiant)
                .orElseThrow(() -> new AccessDeniedException("Compte inconnu"));
        if (utilisateur.getRole() != Role.RESPONSABLE) {
            throw new AccessDeniedException("Réservé aux responsables de filière");
        }
        return utilisateur;
    }

    /** Un compteur par valeur de l'énumération, à 0 si aucune ligne n'existe pour ce statut. */
    private static <E extends Enum<E>> Map<E, Long> compter(Class<E> type, List<Object[]> lignes) {
        Map<E, Long> comptes = new EnumMap<>(type);
        for (E statut : type.getEnumConstants()) {
            comptes.put(statut, 0L);
        }
        for (Object[] ligne : lignes) {
            comptes.put(type.cast(ligne[0]), (Long) ligne[1]);
        }
        return comptes;
    }
}
