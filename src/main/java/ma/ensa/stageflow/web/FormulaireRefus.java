package ma.ensa.stageflow.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class FormulaireRefus {

    @NotBlank(message = "Le motif est obligatoire")
    @Size(max = 500, message = "Le motif ne doit pas dépasser {max} caractères")
    private String motif;

    public String getMotif() {
        return motif;
    }

    /** Un retour à la ligne envoyé par le navigateur (CRLF) compte pour un seul caractère. */
    public void setMotif(String motif) {
        this.motif = motif == null ? null : motif.replace("\r\n", "\n");
    }
}
