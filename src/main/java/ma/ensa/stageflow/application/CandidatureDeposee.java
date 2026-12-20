package ma.ensa.stageflow.application;

import ma.ensa.stageflow.domaine.Candidature;
import ma.ensa.stageflow.domaine.StatutCandidature;

/** Vue en lecture seule d'une candidature de l'étudiant connecté. */
public record CandidatureDeposee(Long id, Long idOffre, String titreOffre, String entreprise, String lettreMotivation,
                                 StatutCandidature statut) {

    static CandidatureDeposee de(Candidature candidature) {
        return new CandidatureDeposee(candidature.getId(), candidature.getOffre().getId(),
                candidature.getOffre().getTitre(),
                candidature.getOffre().getEntreprise().getNom(), candidature.getLettreMotivation(),
                candidature.getStatut());
    }

    public boolean acceptable() {
        return statut == StatutCandidature.RETENUE;
    }

    public boolean retirable() {
        return statut.estRetirable();
    }

    public String libelleStatut() {
        return switch (statut) {
            case SOUMISE -> "soumise";
            case EN_ETUDE -> "en étude";
            case RETENUE -> "retenue";
            case REFUSEE -> "refusée";
            case ACCEPTEE -> "acceptée";
            case RETIREE -> "retirée";
        };
    }
}
