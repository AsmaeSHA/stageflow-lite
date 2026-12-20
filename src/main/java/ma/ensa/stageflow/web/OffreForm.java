package ma.ensa.stageflow.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.ensa.stageflow.application.OffreVue;

/** Saisie du tuteur : les six champs modifiables d'une offre (l'entreprise vient de la session). */
public class OffreForm {

    @NotBlank(message = "Le titre est obligatoire.")
    @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères.")
    private String titre;

    @NotBlank(message = "La description est obligatoire.")
    @Size(max = 4000, message = "La description ne doit pas dépasser 4000 caractères.")
    private String description;

    @NotNull(message = "La filière ciblée est obligatoire.")
    private Long idFiliere;

    @NotNull(message = "La durée est obligatoire.")
    @Min(value = 1, message = "La durée doit être d'au moins 1 semaine.")
    private Integer dureeSemaines;

    @NotBlank(message = "Le lieu est obligatoire.")
    @Size(max = 100, message = "Le lieu ne doit pas dépasser 100 caractères.")
    private String lieu;

    @NotNull(message = "Le nombre de postes est obligatoire.")
    @Min(value = 1, message = "Le nombre de postes doit être d'au moins 1.")
    private Integer nombrePostes;

    public static OffreForm de(OffreVue offre) {
        OffreForm formulaire = new OffreForm();
        formulaire.titre = offre.titre();
        formulaire.description = offre.description();
        formulaire.idFiliere = offre.idFiliere();
        formulaire.dureeSemaines = offre.dureeSemaines();
        formulaire.lieu = offre.lieu();
        formulaire.nombrePostes = offre.nombrePostes();
        return formulaire;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getIdFiliere() {
        return idFiliere;
    }

    public void setIdFiliere(Long idFiliere) {
        this.idFiliere = idFiliere;
    }

    public Integer getDureeSemaines() {
        return dureeSemaines;
    }

    public void setDureeSemaines(Integer dureeSemaines) {
        this.dureeSemaines = dureeSemaines;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public Integer getNombrePostes() {
        return nombrePostes;
    }

    public void setNombrePostes(Integer nombrePostes) {
        this.nombrePostes = nombrePostes;
    }
}
