package com.stageflow.service;

import com.stageflow.domain.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import static org.junit.jupiter.api.Assertions.*;

class CandidatureServiceTest extends ServiceTestBase {

    @Test
    void candidatureValide() {
        Offre o = offrePubliee("Nouveau", 1);
        Candidature c = candidatureService.candidater(user("hugo.bernard"), o.getId(), "Bonjour");
        assertEquals(StatutCandidature.SOUMISE, c.getStatut());
        assertEquals(1, historiqueService.historique(TypeEntite.CANDIDATURE, c.getId()).size());
    }

    @Test
    void uneSeuleCandidatureParOffre() {
        Offre o = offrePubliee("Unique", 1);
        candidatureService.candidater(user("hugo.bernard"), o.getId(), "Une");
        assertThrows(RegleMetierException.class, () -> candidatureService.candidater(user("hugo.bernard"), o.getId(), "Deux"));
    }

    @Test
    void lettreObligatoire() {
        Offre o = offrePubliee("Lettre", 1);
        assertThrows(RegleMetierException.class, () -> candidatureService.candidater(user("hugo.bernard"), o.getId(), "  "));
        assertThrows(RegleMetierException.class, () -> candidatureService.candidater(user("hugo.bernard"), o.getId(), "x".repeat(4001)));
    }

    @Test
    void uniquementOffrePubliee() {
        Utilisateur tuteur = user("tuteur.altea");
        Offre o = offreService.creer(tuteur, form("Brouillon", user("resp.info").getFiliere().getId(), 1));
        assertThrows(RegleMetierException.class, () -> candidatureService.candidater(user("hugo.bernard"), o.getId(), "Lettre"));
    }

    @Test
    void uniquementSaFiliere() {
        Offre gestion = offreParTitre("Assistant contrôle de gestion");
        assertThrows(AccessDeniedException.class, () -> candidatureService.candidater(user("hugo.bernard"), gestion.getId(), "Lettre"));
    }

    @Test
    void maximumCinqCandidaturesActives() {
        Utilisateur hugo = user("hugo.bernard"); // 1 candidature active (dev web)
        for (int i = 0; i < 4; i++) {
            candidatureService.candidater(hugo, offrePubliee("Offre " + i, 1).getId(), "Lettre");
        }
        Offre derniere = offrePubliee("Offre en trop", 1);
        RegleMetierException e = assertThrows(RegleMetierException.class, () -> candidatureService.candidater(hugo, derniere.getId(), "Lettre"));
        assertTrue(e.getMessage().contains("5"));
    }

    @Test
    void uneCandidatureRetireeLibereUnePlace() {
        Utilisateur hugo = user("hugo.bernard");
        Candidature premiere = null;
        for (int i = 0; i < 4; i++) {
            Candidature c = candidatureService.candidater(hugo, offrePubliee("Offre " + i, 1).getId(), "Lettre");
            if (premiere == null) premiere = c;
        }
        candidatureService.retirer(hugo, premiere.getId());
        assertDoesNotThrow(() -> candidatureService.candidater(hugo, offrePubliee("Autre", 1).getId(), "Lettre"));
    }

    @Test
    void traitementParLeTuteur() {
        Utilisateur tuteur = user("tuteur.altea");
        Offre o = offrePubliee("Traitement", 1);
        Candidature c = candidatureService.candidater(user("hugo.bernard"), o.getId(), "Lettre");
        assertThrows(RegleMetierException.class, () -> candidatureService.retenir(tuteur, c.getId())); // pas de saut
        candidatureService.mettreEnEtude(tuteur, c.getId());
        candidatureService.retenir(tuteur, c.getId());
        assertEquals(StatutCandidature.RETENUE, c.getStatut());
        assertEquals(3, historiqueService.historique(TypeEntite.CANDIDATURE, c.getId()).size());
    }

    @Test
    void refusParLeTuteur() {
        Utilisateur tuteur = user("tuteur.altea");
        Offre o = offrePubliee("Refus cand", 1);
        Candidature c = candidatureService.candidater(user("hugo.bernard"), o.getId(), "Lettre");
        candidatureService.mettreEnEtude(tuteur, c.getId());
        candidatureService.refuser(tuteur, c.getId());
        assertEquals(StatutCandidature.REFUSEE, c.getStatut());
        assertThrows(RegleMetierException.class, () -> candidatureService.retirer(user("hugo.bernard"), c.getId()));
    }

    @Test
    void unTuteurNeTraiteQueSesCandidatures() {
        Offre o = offrePubliee("Altéa", 1);
        Candidature c = candidatureService.candidater(user("hugo.bernard"), o.getId(), "Lettre");
        Utilisateur boreal = user("tuteur.boreal");
        assertThrows(AccessDeniedException.class, () -> candidatureService.mettreEnEtude(boreal, c.getId()));
        assertThrows(AccessDeniedException.class, () -> candidatureService.consulterPourTuteur(boreal, c.getId()));
        assertThrows(AccessDeniedException.class, () -> candidatureService.candidaturesRecues(boreal, o.getId()));
    }

    @Test
    void unEtudiantNeVoitQueSesCandidatures() {
        Candidature cLea = candidatureRepository.findByEtudiantOrderByIdDesc(user("lea.martin")).get(0);
        assertThrows(AccessDeniedException.class, () -> candidatureService.retirer(user("hugo.bernard"), cLea.getId()));
        assertThrows(AccessDeniedException.class, () -> candidatureService.maCandidature(user("hugo.bernard"), cLea.getId()));
        assertThrows(AccessDeniedException.class, () -> candidatureService.mesCandidatures(user("tuteur.altea")));
    }

    @Test
    void retraitImpossibleUneFoisRetenue() {
        Candidature sara = candidatureRepository.findByEtudiantOrderByIdDesc(user("sara.benali")).get(0);
        assertEquals(StatutCandidature.RETENUE, sara.getStatut());
        assertThrows(RegleMetierException.class, () -> candidatureService.retirer(user("sara.benali"), sara.getId()));
    }

    @Test
    void acceptationRetireLesAutresEtAttribueUnPoste() {
        Utilisateur tuteur = user("tuteur.altea");
        Utilisateur hugo = user("hugo.bernard");
        Offre o1 = offrePubliee("Cible", 1);
        Offre o2 = offrePubliee("Autre cible", 1);
        Candidature c1 = candidatureService.candidater(hugo, o1.getId(), "Lettre");
        Candidature c2 = candidatureService.candidater(hugo, o2.getId(), "Lettre");
        candidatureService.mettreEnEtude(tuteur, c1.getId());
        candidatureService.retenir(tuteur, c1.getId());
        candidatureService.accepter(hugo, c1.getId());

        assertEquals(StatutCandidature.ACCEPTEE, c1.getStatut());
        assertEquals(StatutCandidature.RETIREE, c2.getStatut());
        assertEquals(StatutOffre.POURVUE, o1.getStatut());
        assertEquals(1, o1.getPostesAttribues());
        assertEquals(StatutOffre.PUBLIEE, o2.getStatut());
        // la candidature de démo (offre « Développeur web junior ») a aussi été retirée
        assertTrue(candidatureRepository.findByEtudiantOrderByIdDesc(hugo).stream()
                .filter(c -> !c.getId().equals(c1.getId())).allMatch(c -> c.getStatut() == StatutCandidature.RETIREE));
        // les retraits automatiques sont historisés
        assertEquals(2, historiqueService.historique(TypeEntite.CANDIDATURE, c2.getId()).size());
        // plus de nouvelle candidature une fois placé
        assertThrows(RegleMetierException.class, () -> candidatureService.candidater(hugo, offrePubliee("Encore", 1).getId(), "Lettre"));
    }

    @Test
    void offreAPlusieursPostesResteOuverteJusquAuDernier() {
        Utilisateur tuteur = user("tuteur.altea");
        Offre o = offrePubliee("Deux postes", 2);
        Candidature a = candidatureService.candidater(user("hugo.bernard"), o.getId(), "Lettre");
        Candidature b = candidatureService.candidater(user("lea.martin"), o.getId(), "Lettre");
        for (Candidature c : new Candidature[]{a, b}) {
            candidatureService.mettreEnEtude(tuteur, c.getId());
            candidatureService.retenir(tuteur, c.getId());
        }
        candidatureService.accepter(user("hugo.bernard"), a.getId());
        assertEquals(StatutOffre.PUBLIEE, o.getStatut());
        candidatureService.accepter(user("lea.martin"), b.getId());
        assertEquals(StatutOffre.POURVUE, o.getStatut());
    }

    @Test
    void acceptationSeulementSiRetenue() {
        Candidature lea = candidatureRepository.findByEtudiantOrderByIdDesc(user("lea.martin")).get(0);
        assertNotEquals(StatutCandidature.RETENUE, lea.getStatut());
        assertThrows(RegleMetierException.class, () -> candidatureService.accepter(user("lea.martin"), lea.getId()));
    }

    @Test
    void tableauDeBord() {
        TableauDeBord t = tableauDeBordService.pour(user("resp.info"));
        assertEquals("Informatique", t.filiere().getNom());
        assertEquals(2, t.offresParStatut().get(StatutOffre.PUBLIEE));
        assertEquals(1, t.offresParStatut().get(StatutOffre.SOUMISE));
        assertEquals(0, t.offresParStatut().get(StatutOffre.POURVUE));
        assertEquals(4, t.nombreCandidatures());
        assertEquals(3, t.etudiantsFiliere());
        assertEquals(0.0, t.tauxPlacement());

        Candidature sara = candidatureRepository.findByEtudiantOrderByIdDesc(user("sara.benali")).get(0);
        candidatureService.accepter(user("sara.benali"), sara.getId());
        TableauDeBord apres = tableauDeBordService.pour(user("resp.info"));
        assertEquals(1, apres.etudiantsPlaces());
        assertEquals(100.0 / 3, apres.tauxPlacement(), 0.001);
        assertThrows(AccessDeniedException.class, () -> tableauDeBordService.pour(user("lea.martin")));
    }

    @Test
    void dateLimiteDepasseeRefuseLaCandidatureEtMasqueLOffre() {
        Offre o = offrePubliee("Expiree", 1);
        o.setDateLimite(java.time.LocalDate.now().minusDays(1));
        offreRepository.save(o);
        Utilisateur hugo = user("hugo.bernard");
        RegleMetierException e = assertThrows(RegleMetierException.class,
                () -> candidatureService.candidater(hugo, o.getId(), "Lettre"));
        assertTrue(e.getMessage().contains("date limite"));
        assertTrue(offreService.rechercher(hugo, null, null).stream().noneMatch(x -> x.getId().equals(o.getId())));
        assertThrows(AccessDeniedException.class, () -> offreService.consulter(hugo, o.getId()));
    }

    @Test
    void dateLimiteAujourdhuiOuFutureResteOuverte() {
        Offre o = offrePubliee("Ouverte", 1);
        o.setDateLimite(java.time.LocalDate.now());
        offreRepository.save(o);
        Utilisateur hugo = user("hugo.bernard");
        assertTrue(offreService.rechercher(hugo, null, null).stream().anyMatch(x -> x.getId().equals(o.getId())));
        assertNotNull(candidatureService.candidater(hugo, o.getId(), "Lettre"));
    }
}
