package com.stageflow.service;

import com.stageflow.domain.Filiere;
import com.stageflow.domain.StatutOffre;

import java.util.Map;

/** Indicateurs de la filière (EF-10). */
public record TableauDeBord(Filiere filiere, Map<StatutOffre, Long> offresParStatut, long nombreCandidatures,
                            long etudiantsPlaces, long etudiantsFiliere) {

    /** Taux de placement en pourcentage (0 si la filière n'a aucun étudiant). */
    public double tauxPlacement() {
        return etudiantsFiliere == 0 ? 0 : 100.0 * etudiantsPlaces / etudiantsFiliere;
    }
}
