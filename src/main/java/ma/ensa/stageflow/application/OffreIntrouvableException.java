package ma.ensa.stageflow.application;

public class OffreIntrouvableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public OffreIntrouvableException(Long id) {
        super("Offre introuvable : " + id);
    }
}
