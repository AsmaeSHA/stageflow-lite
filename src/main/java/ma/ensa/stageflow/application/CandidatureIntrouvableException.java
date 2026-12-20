package ma.ensa.stageflow.application;

public class CandidatureIntrouvableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CandidatureIntrouvableException(Long id) {
        super("Candidature introuvable : " + id);
    }
}
