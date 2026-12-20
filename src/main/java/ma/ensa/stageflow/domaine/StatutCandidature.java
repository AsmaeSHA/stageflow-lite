package ma.ensa.stageflow.domaine;

public enum StatutCandidature {
    SOUMISE, EN_ETUDE, RETENUE, REFUSEE, ACCEPTEE, RETIREE;

    /** Seules les candidatures actives comptent dans la limite par étudiant. */
    public boolean estActive() {
        return this == SOUMISE || this == EN_ETUDE || this == RETENUE;
    }
}
