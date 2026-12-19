package com.stageflow.domain;

import java.util.Set;

/** RG-01 : brouillon → soumise → publiée → pourvue, et rien d'autre (sauf refus : soumise → brouillon, EF-04). */
public enum StatutOffre {
    BROUILLON("Brouillon"), SOUMISE("Soumise"), PUBLIEE("Publiée"), POURVUE("Pourvue");

    private final String libelle;

    StatutOffre(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }

    public Set<StatutOffre> suivants() {
        return switch (this) {
            case BROUILLON -> Set.of(SOUMISE);
            case SOUMISE -> Set.of(PUBLIEE, BROUILLON);
            case PUBLIEE -> Set.of(POURVUE);
            case POURVUE -> Set.of();
        };
    }

    public boolean peutPasserA(StatutOffre cible) { return suivants().contains(cible); }
}
