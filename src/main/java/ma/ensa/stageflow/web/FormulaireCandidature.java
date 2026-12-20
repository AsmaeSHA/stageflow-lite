package ma.ensa.stageflow.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class FormulaireCandidature {

    private static final int LONGUEUR_MAX_LETTRE = 4000;

    @NotBlank(message = "La lettre de motivation est obligatoire")
    @Size(max = LONGUEUR_MAX_LETTRE, message = "La lettre de motivation ne doit pas dépasser {max} caractères")
    private String lettreMotivation;

    public String getLettreMotivation() {
        return lettreMotivation;
    }

    /** Un retour à la ligne envoyé par le navigateur (CRLF) compte pour un seul caractère. */
    public void setLettreMotivation(String lettreMotivation) {
        this.lettreMotivation = lettreMotivation == null ? null : lettreMotivation.replace("\r\n", "\n");
    }
}
