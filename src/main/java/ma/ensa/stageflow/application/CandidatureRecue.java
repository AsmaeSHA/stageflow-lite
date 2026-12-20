package ma.ensa.stageflow.application;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import ma.ensa.stageflow.domaine.Candidature;
import ma.ensa.stageflow.domaine.HistoriqueStatut;
import ma.ensa.stageflow.domaine.StatutCandidature;

/** Vue en lecture seule d'une candidature reçue par une offre de l'entreprise du tuteur. */
public record CandidatureRecue(Long id, String nomCandidat, String titreOffre, String lettre,
                               StatutCandidature statut, List<EntreeHistorique> historique) {

    /** Un changement de statut ; l'ancien statut est vide à la création. */
    public record EntreeHistorique(StatutCandidature ancienStatut, StatutCandidature nouveauStatut,
                                   String auteur, LocalDateTime dateHeure) {

        public String libelleAncien() {
            return ancienStatut == null ? "" : libelle(ancienStatut);
        }

        public String libelleNouveau() {
            return libelle(nouveauStatut);
        }

        private static EntreeHistorique de(HistoriqueStatut entree) {
            StatutCandidature ancien = entree.getAncienStatut() == null
                    ? null : StatutCandidature.valueOf(entree.getAncienStatut());
            return new EntreeHistorique(ancien, StatutCandidature.valueOf(entree.getNouveauStatut()),
                    entree.getAuteur().getNomAffiche(),
                    LocalDateTime.ofInstant(entree.getDateHeure(), ZoneId.systemDefault()));
        }
    }

    static CandidatureRecue de(Candidature candidature, List<HistoriqueStatut> historique) {
        return new CandidatureRecue(candidature.getId(), candidature.getEtudiant().getNomAffiche(),
                candidature.getOffre().getTitre(), candidature.getLettreMotivation(), candidature.getStatut(),
                historique.stream().map(EntreeHistorique::de).toList());
    }

    /** Affichage seulement : le service reste seul juge de la transition. */
    public boolean peutEtreMiseEnEtude() {
        return statut == StatutCandidature.SOUMISE;
    }

    /** Affichage seulement : le service reste seul juge de la transition. */
    public boolean peutEtreDecidee() {
        return statut == StatutCandidature.EN_ETUDE;
    }

    public String libelleStatut() {
        return libelle(statut);
    }

    private static String libelle(StatutCandidature statut) {
        return switch (statut) {
            case SOUMISE -> "Soumise";
            case EN_ETUDE -> "En étude";
            case RETENUE -> "Retenue";
            case REFUSEE -> "Refusée";
            case ACCEPTEE -> "Acceptée";
            case RETIREE -> "Retirée";
        };
    }
}
