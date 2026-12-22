package fr.stageflow.service;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class OffreForm {
    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 200, message = "Le titre ne doit pas dépasser 200 caractères")
    private String titre;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 4000, message = "La description ne doit pas dépasser 4000 caractères")
    private String description;

    @NotNull(message = "La filière ciblée est obligatoire")
    private Long filiereId;

    @NotNull(message = "La durée est obligatoire")
    @Min(value = 1, message = "La durée doit être d'au moins 1 semaine")
    @Max(value = 52, message = "La durée ne peut pas dépasser 52 semaines")
    private Integer dureeSemaines;

    @NotBlank(message = "Le lieu est obligatoire")
    @Size(max = 200, message = "Le lieu ne doit pas dépasser 200 caractères")
    private String lieu;

    @NotNull(message = "Le nombre de postes est obligatoire")
    @Min(value = 1, message = "Il faut au moins 1 poste")
    @Max(value = 100, message = "Au maximum 100 postes")
    private Integer nombrePostes;

    @FutureOrPresent(message = "La date limite ne peut pas être dans le passé")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateLimite;

    public LocalDate getDateLimite() { return dateLimite; }
    public void setDateLimite(LocalDate dateLimite) { this.dateLimite = dateLimite; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getFiliereId() { return filiereId; }
    public void setFiliereId(Long filiereId) { this.filiereId = filiereId; }
    public Integer getDureeSemaines() { return dureeSemaines; }
    public void setDureeSemaines(Integer dureeSemaines) { this.dureeSemaines = dureeSemaines; }
    public String getLieu() { return lieu; }
    public void setLieu(String lieu) { this.lieu = lieu; }
    public Integer getNombrePostes() { return nombrePostes; }
    public void setNombrePostes(Integer nombrePostes) { this.nombrePostes = nombrePostes; }
}
