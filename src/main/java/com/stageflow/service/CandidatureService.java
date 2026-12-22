package com.stageflow.service;

import com.stageflow.domain.*;
import com.stageflow.repository.CandidatureRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class CandidatureService {
    public static final int MAX_CANDIDATURES_ACTIVES = 5;
    static final Set<StatutCandidature> ACTIVES = EnumSet.of(
            StatutCandidature.SOUMISE, StatutCandidature.EN_ETUDE, StatutCandidature.RETENUE);

    private final CandidatureRepository candidatures;
    private final OffreService offreService;
    private final HistoriqueService historique;

    public CandidatureService(CandidatureRepository candidatures, OffreService offreService, HistoriqueService historique) {
        this.candidatures = candidatures;
        this.offreService = offreService;
        this.historique = historique;
    }

    private Candidature charger(Long id) {
        return candidatures.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Candidature introuvable."));
    }

    private Candidature chargerPourEtudiant(Utilisateur etudiant, Long id) {
        OffreService.exigerRole(etudiant, Role.ETUDIANT);
        Candidature c = charger(id);
        if (!c.getEtudiant().getId().equals(etudiant.getId())) throw new AccessDeniedException("Candidature d'un autre étudiant.");
        return c;
    }

    private Candidature chargerPourTuteur(Utilisateur tuteur, Long id) {
        OffreService.exigerRole(tuteur, Role.TUTEUR);
        Candidature c = charger(id);
        if (!OffreService.memeId(c.getOffre().getEntreprise(), tuteur.getEntreprise())) {
            throw new AccessDeniedException("Candidature reçue par une autre entreprise.");
        }
        return c;
    }

    // ---------- Étudiant ----------

    @Transactional(readOnly = true)
    public List<Candidature> mesCandidatures(Utilisateur etudiant) {
        OffreService.exigerRole(etudiant, Role.ETUDIANT);
        return candidatures.findByEtudiantOrderByIdDesc(etudiant);
    }

    @Transactional(readOnly = true)
    public Candidature maCandidature(Utilisateur etudiant, Long id) { return chargerPourEtudiant(etudiant, id); }

    @Transactional(readOnly = true)
    public boolean aDejaCandidate(Utilisateur etudiant, Offre offre) {
        return candidatures.existsByOffreAndEtudiant(offre, etudiant);
    }

    public Candidature candidater(Utilisateur etudiant, Long offreId, String lettre) {
        OffreService.exigerRole(etudiant, Role.ETUDIANT);
        Offre offre = offreService.charger(offreId);
        // RG-03 : uniquement une offre de sa propre filière
        if (!OffreService.memeId(offre.getFiliere(), etudiant.getFiliere())) {
            throw new AccessDeniedException("Cette offre n'appartient pas à votre filière.");
        }
        if (offre.getStatut() != StatutOffre.PUBLIEE) throw new RegleMetierException("Cette offre n'est pas publiée.");
        if (offre.estExpiree()) {
            throw new RegleMetierException("La date limite de candidature de cette offre est dépassée (" + offre.getDateLimite() + ") : les candidatures sont closes.");
        }
        if (lettre == null || lettre.isBlank()) throw new RegleMetierException("La lettre de motivation est obligatoire.");
        if (lettre.length() > 4000) throw new RegleMetierException("La lettre de motivation est limitée à 4000 caractères.");
        if (candidatures.existsByEtudiantAndStatut(etudiant, StatutCandidature.ACCEPTEE)) {
            throw new RegleMetierException("Vous avez déjà accepté un stage : vous ne pouvez plus candidater.");
        }
        if (candidatures.existsByOffreAndEtudiant(offre, etudiant)) {
            throw new RegleMetierException("Vous avez déjà candidaté à cette offre.");
        }
        if (candidatures.countByEtudiantAndStatutIn(etudiant, ACTIVES) >= MAX_CANDIDATURES_ACTIVES) {
            throw new RegleMetierException("Vous avez déjà " + MAX_CANDIDATURES_ACTIVES + " candidatures actives (maximum).");
        }
        Candidature c = new Candidature();
        c.setOffre(offre);
        c.setEtudiant(etudiant);
        c.setLettreMotivation(lettre.trim());
        candidatures.save(c);
        historique.tracer(TypeEntite.CANDIDATURE, c.getId(), null, StatutCandidature.SOUMISE, etudiant);
        return c;
    }

    /** EF-09 : retrait tant que la candidature n'est pas retenue. */
    public void retirer(Utilisateur etudiant, Long id) {
        Candidature c = chargerPourEtudiant(etudiant, id);
        if (c.getStatut() != StatutCandidature.SOUMISE && c.getStatut() != StatutCandidature.EN_ETUDE) {
            throw new RegleMetierException("Seule une candidature non retenue peut être retirée.");
        }
        changerStatut(c, StatutCandidature.RETIREE, etudiant);
    }

    /** EF-08 : acceptation d'une candidature retenue. */
    public void accepter(Utilisateur etudiant, Long id) {
        Candidature c = chargerPourEtudiant(etudiant, id);
        if (c.getStatut() != StatutCandidature.RETENUE) {
            throw new RegleMetierException("Seule une candidature retenue peut être acceptée.");
        }
        Offre offre = c.getOffre();
        if (offre.getStatut() != StatutOffre.PUBLIEE || offre.postesRestants() <= 0) {
            throw new RegleMetierException("Il n'y a plus de poste disponible pour cette offre.");
        }
        changerStatut(c, StatutCandidature.ACCEPTEE, etudiant);
        for (Candidature autre : candidatures.findByEtudiantAndStatutIn(etudiant, ACTIVES)) {
            if (!autre.getId().equals(c.getId())) changerStatut(autre, StatutCandidature.RETIREE, etudiant);
        }
        offre.setPostesAttribues(offre.getPostesAttribues() + 1);
        if (offre.postesRestants() == 0) offreService.changerStatut(offre, StatutOffre.POURVUE, etudiant);
    }

    // ---------- Tuteur ----------

    @Transactional(readOnly = true)
    public List<Candidature> candidaturesRecues(Utilisateur tuteur, Long offreId) {
        Offre offre = offreService.consulter(tuteur, offreId);
        return candidatures.findByOffreOrderByIdAsc(offre);
    }

    @Transactional(readOnly = true)
    public Candidature consulterPourTuteur(Utilisateur tuteur, Long id) { return chargerPourTuteur(tuteur, id); }

    public Candidature mettreEnEtude(Utilisateur tuteur, Long id) { return traiter(tuteur, id, StatutCandidature.EN_ETUDE); }

    public Candidature retenir(Utilisateur tuteur, Long id) {
        Candidature c = chargerPourTuteur(tuteur, id);
        if (c.getOffre().postesRestants() <= 0) throw new RegleMetierException("Tous les postes de l'offre sont attribués.");
        return traiter(tuteur, id, StatutCandidature.RETENUE);
    }

    public Candidature refuser(Utilisateur tuteur, Long id) { return traiter(tuteur, id, StatutCandidature.REFUSEE); }

    private Candidature traiter(Utilisateur tuteur, Long id, StatutCandidature cible) {
        Candidature c = chargerPourTuteur(tuteur, id);
        if (c.getOffre().getStatut() != StatutOffre.PUBLIEE) {
            throw new RegleMetierException("L'offre n'est plus ouverte aux candidatures.");
        }
        changerStatut(c, cible, tuteur);
        return c;
    }

    private void changerStatut(Candidature c, StatutCandidature cible, Utilisateur acteur) {
        StatutCandidature ancien = c.getStatut();
        if (!ancien.peutPasserA(cible)) {
            throw new RegleMetierException("Passage impossible : " + ancien.getLibelle() + " → " + cible.getLibelle() + ".");
        }
        c.setStatut(cible);
        candidatures.save(c);
        historique.tracer(TypeEntite.CANDIDATURE, c.getId(), ancien, cible, acteur);
    }
}
