package fr.stageflow.service;

/** Violation d'une règle de gestion (message affichable à l'utilisateur). */
public class RegleMetierException extends RuntimeException {
    public RegleMetierException(String message) {
        super(message);
    }
}
