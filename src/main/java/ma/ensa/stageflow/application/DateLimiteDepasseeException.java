package ma.ensa.stageflow.application;

import org.springframework.security.access.AccessDeniedException;

/** Refus d'accès à une offre dont la date limite de candidature est dépassée. */
public class DateLimiteDepasseeException extends AccessDeniedException {

    private static final long serialVersionUID = 1L;

    public DateLimiteDepasseeException() {
        super("La date limite de candidature est dépassée");
    }
}
