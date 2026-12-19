package fr.stageflow.domain;

import java.util.EnumSet;
import java.util.Set;

/** Cycle de vie d'une offre (RG-01). Le refus (SOUMISE vers BROUILLON) découle de EF-04. */
public enum StatutOffre {
    BROUILLON("Brouillon"),
    SOUMISE("Soumise"),
    PUBLIEE("Publiée"),
    POURVUE("Pourvue");

    private final String libelle;

    StatutOffre(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    public Set<StatutOffre> suivants() {
        return switch (this) {
            case BROUILLON -> EnumSet.of(SOUMISE);
            case SOUMISE -> EnumSet.of(PUBLIEE, BROUILLON);
            case PUBLIEE -> EnumSet.of(POURVUE);
            case POURVUE -> EnumSet.noneOf(StatutOffre.class);
        };
    }

    public boolean peutPasserA(StatutOffre cible) {
        return suivants().contains(cible);
    }
}
