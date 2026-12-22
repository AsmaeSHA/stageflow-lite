package com.stageflow.service;

import com.stageflow.domain.Offre;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter @Setter
public class OffreForm {
    @NotBlank(message = "Le titre est obligatoire.") @Size(max = 200, message = "Le titre est limité à 200 caractères.")
    private String titre;
    @NotBlank(message = "La description est obligatoire.") @Size(max = 4000, message = "La description est limitée à 4000 caractères.")
    private String description;
    @NotNull(message = "La filière ciblée est obligatoire.")
    private Long filiereId;
    @NotNull(message = "La durée est obligatoire.") @Min(value = 1, message = "La durée doit être d'au moins 1 semaine.") @Max(value = 52, message = "La durée ne peut pas dépasser 52 semaines.")
    private Integer dureeSemaines;
    @NotBlank(message = "Le lieu est obligatoire.") @Size(max = 200, message = "Le lieu est limité à 200 caractères.")
    private String lieu;
    @NotNull(message = "Le nombre de postes est obligatoire.") @Min(value = 1, message = "Il faut au moins 1 poste.") @Max(value = 100, message = "Le nombre de postes est limité à 100.")
    private Integer nombrePostes;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @FutureOrPresent(message = "La date limite ne peut pas être dans le passé.")
    private LocalDate dateLimite;

    public static OffreForm depuis(Offre o) {
        OffreForm f = new OffreForm();
        f.titre = o.getTitre();
        f.description = o.getDescription();
        f.filiereId = o.getFiliere().getId();
        f.dureeSemaines = o.getDureeSemaines();
        f.lieu = o.getLieu();
        f.nombrePostes = o.getNombrePostes();
        f.dateLimite = o.getDateLimite();
        return f;
    }
}
