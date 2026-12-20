package ma.ensa.stageflow.application;

import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.StatutOffre;

/** Vue en lecture seule d'une offre, pour le responsable de filière. */
public record OffreAValider(Long id, String titre, String description, String filiere, String entreprise,
                            Integer dureeSemaines, String lieu, Integer nombrePostes, StatutOffre statut) {

    static OffreAValider de(Offre offre) {
        return new OffreAValider(offre.getId(), offre.getTitre(), offre.getDescription(),
                offre.getFiliereCiblee().getNom(), offre.getEntreprise().getNom(), offre.getDureeSemaines(),
                offre.getLieu(), offre.getNombrePostes(), offre.getStatut());
    }

    public boolean estSoumise() {
        return statut == StatutOffre.SOUMISE;
    }
}
