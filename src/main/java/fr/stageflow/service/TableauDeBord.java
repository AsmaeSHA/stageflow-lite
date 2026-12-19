package fr.stageflow.service;

import fr.stageflow.domain.StatutOffre;

import java.util.Map;

public record TableauDeBord(String filiere, Map<StatutOffre, Long> offresParStatut, long nombreCandidatures,
                            long etudiantsPlaces, long etudiantsFiliere, double tauxPlacement) {
}
