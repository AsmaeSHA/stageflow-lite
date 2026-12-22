package ma.ensa.stageflow.application;

import java.time.LocalDate;

/** Champs d'une offre saisis par le tuteur ; la date limite de candidature est facultative. */
public record SaisieOffre(String titre, String description, Long idFiliere, Integer dureeSemaines, String lieu,
                          Integer nombrePostes, LocalDate dateLimiteCandidature) {}
