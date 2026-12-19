package com.stageflow.domain;

import java.util.Set;

public enum StatutCandidature {
    SOUMISE("Soumise"), EN_ETUDE("En étude"), RETENUE("Retenue"), REFUSEE("Refusée"),
    ACCEPTEE("Acceptée"), RETIREE("Retirée");

    private final String libelle;

    StatutCandidature(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }

    /** Une candidature est « active » tant qu'elle est en cours de traitement. */
    public boolean isActive() { return this == SOUMISE || this == EN_ETUDE || this == RETENUE; }

    public Set<StatutCandidature> suivants() {
        return switch (this) {
            case SOUMISE -> Set.of(EN_ETUDE, RETIREE);
            case EN_ETUDE -> Set.of(RETENUE, REFUSEE, RETIREE);
            case RETENUE -> Set.of(ACCEPTEE, RETIREE);
            case REFUSEE, ACCEPTEE, RETIREE -> Set.of();
        };
    }

    public boolean peutPasserA(StatutCandidature cible) { return suivants().contains(cible); }
}
