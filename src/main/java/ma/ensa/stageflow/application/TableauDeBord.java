package ma.ensa.stageflow.application;

import java.util.Map;
import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.domaine.StatutOffre;

/** Tableau de bord d'une filière (EF-10) : une copie en lecture seule des comptages, sans entité JPA. */
public record TableauDeBord(String codeFiliere, String nomFiliere,
                            Map<StatutOffre, Long> offresParStatut,
                            Map<StatutCandidature, Long> candidaturesParStatut,
                            long nombreEtudiants, long nombreEtudiantsPlaces) {

    public long totalCandidatures() {
        return candidaturesParStatut.values().stream().mapToLong(Long::longValue).sum();
    }

    /** Étudiants placés / étudiants de la filière, entre 0 et 1 ; 0 si la filière n'a aucun étudiant. */
    public double tauxPlacement() {
        if (nombreEtudiants == 0) {
            return 0;
        }
        return (double) nombreEtudiantsPlaces / nombreEtudiants;
    }
}
