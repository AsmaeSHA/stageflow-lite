package fr.stageflow.domain;

import java.util.EnumSet;
import java.util.Set;

public enum StatutCandidature {
    SOUMISE("Soumise", true),
    EN_ETUDE("En étude", true),
    RETENUE("Retenue", true),
    REFUSEE("Refusée", false),
    ACCEPTEE("Acceptée", false),
    RETIREE("Retirée", false);

    private final String libelle;
    private final boolean active;

    StatutCandidature(String libelle, boolean active) {
        this.libelle = libelle;
        this.active = active;
    }

    public String getLibelle() {
        return libelle;
    }

    /** Une candidature active compte dans la limite de 5 par étudiant. */
    public boolean isActive() {
        return active;
    }

    public Set<StatutCandidature> suivants() {
        return switch (this) {
            case SOUMISE -> EnumSet.of(EN_ETUDE, RETIREE);
            case EN_ETUDE -> EnumSet.of(RETENUE, REFUSEE, RETIREE);
            case RETENUE -> EnumSet.of(ACCEPTEE, RETIREE);
            default -> EnumSet.noneOf(StatutCandidature.class);
        };
    }

    public boolean peutPasserA(StatutCandidature cible) {
        return suivants().contains(cible);
    }
}
