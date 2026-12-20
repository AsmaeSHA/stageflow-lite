package ma.ensa.stageflow.application;

import ma.ensa.stageflow.domaine.Offre;

/** Vue en lecture seule d'une offre ouverte à la candidature, pour l'étudiant. */
public record OffreOuverte(Long id, String titre, String description, String entreprise,
                           Integer dureeSemaines, String lieu, Integer nombrePostes) {

    static OffreOuverte de(Offre offre) {
        return new OffreOuverte(offre.getId(), offre.getTitre(), offre.getDescription(),
                offre.getEntreprise().getNom(), offre.getDureeSemaines(), offre.getLieu(),
                offre.getNombrePostes());
    }
}
