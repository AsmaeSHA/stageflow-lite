package ma.ensa.stageflow.application;

public class FiliereIntrouvableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public FiliereIntrouvableException(Long id) {
        super("Filière introuvable : " + id);
    }
}
