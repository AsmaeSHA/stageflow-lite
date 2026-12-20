package ma.ensa.stageflow.domaine;

public enum StatutCandidature {
    SOUMISE, EN_ETUDE, RETENUE, REFUSEE, ACCEPTEE, RETIREE;

    /** Seules les candidatures actives comptent dans la limite par étudiant. */
    public boolean estActive() {
        return this == SOUMISE || this == EN_ETUDE || this == RETENUE;
    }

    /** Retrait par l'étudiant : une candidature retenue ne peut pas être retirée à la main (EF-09). */
    public boolean estRetirable() {
        return this == SOUMISE || this == EN_ETUDE;
    }
}
