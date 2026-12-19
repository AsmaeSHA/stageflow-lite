package fr.stageflow.service;

import fr.stageflow.domain.Role;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.CandidatureRepository;
import fr.stageflow.repository.OffreRepository;
import fr.stageflow.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class StatistiqueService {
    private final OffreRepository offres;
    private final CandidatureRepository candidatures;
    private final UtilisateurRepository utilisateurs;

    public StatistiqueService(OffreRepository offres, CandidatureRepository candidatures,
                              UtilisateurRepository utilisateurs) {
        this.offres = offres;
        this.candidatures = candidatures;
        this.utilisateurs = utilisateurs;
    }

    public TableauDeBord tableauDeBord(Utilisateur responsable) {
        OffreService.exigerRole(responsable, Role.RESPONSABLE);
        Long filiereId = responsable.getFiliere().getId();
        Map<StatutOffre, Long> parStatut = new EnumMap<>(StatutOffre.class);
        for (StatutOffre s : StatutOffre.values()) {
            parStatut.put(s, offres.countByFiliereIdAndStatut(filiereId, s));
        }
        long total = candidatures.countByOffreFiliereId(filiereId);
        long places = candidatures.countByStatutAndEtudiantFiliereId(StatutCandidature.ACCEPTEE, filiereId);
        long etudiants = utilisateurs.countByRoleAndFiliereId(Role.ETUDIANT, filiereId);
        return new TableauDeBord(responsable.getFiliere().getNom(), parStatut, total, places, etudiants,
                calculerTaux(places, etudiants));
    }

    /** Taux de placement en pourcentage (étudiants ayant accepté un stage / étudiants de la filière). */
    public static double calculerTaux(long places, long etudiants) {
        if (etudiants <= 0) {
            return 0.0;
        }
        return Math.round(places * 1000.0 / etudiants) / 10.0;
    }
}
