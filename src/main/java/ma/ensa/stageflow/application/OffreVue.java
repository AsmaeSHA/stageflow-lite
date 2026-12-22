package ma.ensa.stageflow.application;

import java.time.LocalDate;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.StatutOffre;

/** Vue en lecture seule d'une offre, pour le tuteur de l'entreprise. */
public record OffreVue(Long id, String titre, String description, Long idFiliere, String filiere,
                       String entreprise, Integer dureeSemaines, String lieu, Integer nombrePostes,
                       StatutOffre statut, String dernierMotif, LocalDate dateLimiteCandidature) {

    static OffreVue de(Offre offre, String dernierMotif) {
        return new OffreVue(offre.getId(), offre.getTitre(), offre.getDescription(),
                offre.getFiliereCiblee().getId(), offre.getFiliereCiblee().getNom(),
                offre.getEntreprise().getNom(), offre.getDureeSemaines(), offre.getLieu(),
                offre.getNombrePostes(), offre.getStatut(), dernierMotif, offre.getDateLimiteCandidature());
    }

    public boolean estBrouillon() {
        return statut == StatutOffre.BROUILLON;
    }
}
