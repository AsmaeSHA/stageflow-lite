package fr.stageflow.service;

import fr.stageflow.domain.*;
import fr.stageflow.domain.HistoriqueStatut.TypeObjet;
import fr.stageflow.repository.CandidatureRepository;
import fr.stageflow.repository.OffreRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class CandidatureService {
    public static final int MAX_CANDIDATURES_ACTIVES = 5;

    private static final Set<StatutCandidature> ACTIFS = EnumSet.of(StatutCandidature.SOUMISE,
            StatutCandidature.EN_ETUDE, StatutCandidature.RETENUE);

    private final CandidatureRepository candidatures;
    private final OffreRepository offres;
    private final OffreService offreService;
    private final HistoriqueService historique;

    public CandidatureService(CandidatureRepository candidatures, OffreRepository offres,
                              OffreService offreService, HistoriqueService historique) {
        this.candidatures = candidatures;
        this.offres = offres;
        this.offreService = offreService;
        this.historique = historique;
    }

    // ---------- Étudiant ----------

    public Candidature candidater(Utilisateur etudiant, Long offreId, String lettre) {
        OffreService.exigerRole(etudiant, Role.ETUDIANT);
        // RG-03 : offre publiée de sa propre filière (sinon accès refusé / introuvable)
        Offre offre = offres.findById(offreId)
                .orElseThrow(() -> new RessourceIntrouvableException("Offre introuvable"));
        if (!offre.getFiliere().getId().equals(etudiant.getFiliere().getId())
                || offre.getStatut() != StatutOffre.PUBLIEE) {
            throw new AccessDeniedException("On ne candidate qu'à une offre publiée de sa filière");
        }
        if (offre.isDateLimiteDepassee(LocalDate.now())) {
            throw new RegleMetierException("La date limite de candidature de cette offre est dépassée (le "
                    + offre.getDateLimite().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    + ") : les candidatures sont closes.");
        }
        if (lettre == null || lettre.isBlank()) {
            throw new RegleMetierException("La lettre de motivation est obligatoire.");
        }
        if (lettre.length() > 4000) {
            throw new RegleMetierException("La lettre de motivation ne doit pas dépasser 4000 caractères.");
        }
        if (candidatures.existsByEtudiantIdAndStatut(etudiant.getId(), StatutCandidature.ACCEPTEE)) {
            throw new RegleMetierException("Vous avez déjà accepté un stage : vous ne pouvez plus candidater.");
        }
        if (candidatures.existsByOffreIdAndEtudiantId(offreId, etudiant.getId())) {
            throw new RegleMetierException("Vous avez déjà candidaté à cette offre.");
        }
        if (candidatures.countByEtudiantIdAndStatutIn(etudiant.getId(), ACTIFS) >= MAX_CANDIDATURES_ACTIVES) {
            throw new RegleMetierException("Vous ne pouvez pas avoir plus de " + MAX_CANDIDATURES_ACTIVES
                    + " candidatures actives.");
        }
        Candidature c = candidatures.save(new Candidature(offre, etudiant, lettre.trim()));
        historique.enregistrer(TypeObjet.CANDIDATURE, c.getId(), null, StatutCandidature.SOUMISE,
                etudiant.getIdentifiant(), "Dépôt de la candidature");
        return c;
    }

    @Transactional(readOnly = true)
    public List<Candidature> mesCandidatures(Utilisateur etudiant) {
        OffreService.exigerRole(etudiant, Role.ETUDIANT);
        return candidatures.findByEtudiantIdOrderByIdDesc(etudiant.getId());
    }

    @Transactional(readOnly = true)
    public Candidature candidaturePourEtudiant(Utilisateur etudiant, Long id) {
        OffreService.exigerRole(etudiant, Role.ETUDIANT);
        Candidature c = trouver(id);
        if (!c.getEtudiant().getId().equals(etudiant.getId())) {
            throw new AccessDeniedException("Cette candidature n'est pas la vôtre");
        }
        return c;
    }

    /** EF-08 : acceptation d'une candidature retenue. */
    public Candidature accepter(Utilisateur etudiant, Long id) {
        Candidature c = candidaturePourEtudiant(etudiant, id);
        Offre offre = c.getOffre();
        if (c.getStatut() != StatutCandidature.RETENUE) {
            throw new RegleMetierException("Seule une candidature retenue peut être acceptée.");
        }
        if (offre.getPostesRestants() <= 0) {
            throw new RegleMetierException("Plus aucun poste n'est disponible pour cette offre.");
        }
        changerStatut(c, StatutCandidature.ACCEPTEE, etudiant, "Acceptation du stage");
        offre.attribuerUnPoste();
        if (offre.getPostesRestants() == 0) {
            offreService.changerStatut(offre, StatutOffre.POURVUE, etudiant, "Tous les postes sont attribués");
        }
        for (Candidature autre : candidatures.findByEtudiantIdAndStatutIn(etudiant.getId(), ACTIFS)) {
            if (!autre.getId().equals(c.getId())) {
                changerStatut(autre, StatutCandidature.RETIREE, etudiant,
                        "Retrait automatique suite à l'acceptation d'un stage");
            }
        }
        return c;
    }

    /** EF-09 : retrait tant que la candidature n'est pas retenue. */
    public Candidature retirer(Utilisateur etudiant, Long id) {
        Candidature c = candidaturePourEtudiant(etudiant, id);
        if (c.getStatut() != StatutCandidature.SOUMISE && c.getStatut() != StatutCandidature.EN_ETUDE) {
            throw new RegleMetierException("Une candidature ne peut être retirée que tant qu'elle n'est pas retenue.");
        }
        changerStatut(c, StatutCandidature.RETIREE, etudiant, "Retrait par l'étudiant");
        return c;
    }

    // ---------- Tuteur ----------

    @Transactional(readOnly = true)
    public List<Candidature> candidaturesDeLEntreprise(Utilisateur tuteur) {
        OffreService.exigerRole(tuteur, Role.TUTEUR);
        return candidatures.findByOffreEntrepriseIdOrderByIdDesc(tuteur.getEntreprise().getId());
    }

    @Transactional(readOnly = true)
    public List<Candidature> candidaturesDeLOffre(Utilisateur tuteur, Long offreId) {
        offreService.offrePourTuteur(tuteur, offreId);
        return candidatures.findByOffreIdOrderByIdAsc(offreId);
    }

    @Transactional(readOnly = true)
    public Candidature candidaturePourTuteur(Utilisateur tuteur, Long id) {
        OffreService.exigerRole(tuteur, Role.TUTEUR);
        Candidature c = trouver(id);
        if (!c.getOffre().getEntreprise().getId().equals(tuteur.getEntreprise().getId())) {
            throw new AccessDeniedException("Cette candidature ne concerne pas votre entreprise");
        }
        return c;
    }

    /** EF-07 : soumise vers en étude, puis retenue ou refusée. */
    public Candidature traiter(Utilisateur tuteur, Long id, StatutCandidature cible) {
        Candidature c = candidaturePourTuteur(tuteur, id);
        if (cible != StatutCandidature.EN_ETUDE && cible != StatutCandidature.RETENUE
                && cible != StatutCandidature.REFUSEE) {
            throw new RegleMetierException("Action non autorisée pour un tuteur.");
        }
        changerStatut(c, cible, tuteur, "Traitement par le tuteur");
        return c;
    }

    // ---------- Interne ----------

    private void changerStatut(Candidature c, StatutCandidature cible, Utilisateur acteur, String commentaire) {
        StatutCandidature ancien = c.getStatut();
        if (!ancien.peutPasserA(cible)) {
            throw new RegleMetierException("Passage impossible de « " + ancien.getLibelle() + " » à « "
                    + cible.getLibelle() + " ».");
        }
        c.setStatut(cible);
        historique.enregistrer(TypeObjet.CANDIDATURE, c.getId(), ancien, cible, acteur.getIdentifiant(),
                commentaire);
    }

    private Candidature trouver(Long id) {
        return candidatures.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Candidature introuvable"));
    }
}
