package com.stageflow.service;

import com.stageflow.domain.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OffreServiceTest extends ServiceTestBase {

    @Test
    void uneOffreCreeeEstEnBrouillonEtHistorisee() {
        Utilisateur tuteur = user("tuteur.altea");
        Offre o = offreService.creer(tuteur, form("Stage test", user("resp.info").getFiliere().getId(), 1));
        assertEquals(StatutOffre.BROUILLON, o.getStatut());
        List<HistoriqueStatut> h = historiqueService.historique(TypeEntite.OFFRE, o.getId());
        assertEquals(1, h.size());
        assertNull(h.get(0).getAncienStatut());
        assertEquals("BROUILLON", h.get(0).getNouveauStatut());
    }

    @Test
    void cycleCompletEtHistorique() {
        Offre o = offrePubliee("Cycle", 1);
        assertEquals(StatutOffre.PUBLIEE, o.getStatut());
        List<HistoriqueStatut> h = historiqueService.historique(TypeEntite.OFFRE, o.getId());
        assertEquals(3, h.size());
        assertEquals("SOUMISE", h.get(1).getNouveauStatut());
        assertEquals("BROUILLON", h.get(1).getAncienStatut());
        assertTrue(h.get(2).getActeur().contains("resp.info"));
        assertNotNull(h.get(2).getDate());
    }

    @Test
    void impossibleDeSauterUneEtape() {
        Utilisateur tuteur = user("tuteur.altea");
        Offre o = offreService.creer(tuteur, form("Saut", user("resp.info").getFiliere().getId(), 1));
        assertThrows(RegleMetierException.class, () -> offreService.publier(user("resp.info"), o.getId()));
        offreService.soumettre(tuteur, o.getId());
        assertThrows(RegleMetierException.class, () -> offreService.soumettre(tuteur, o.getId()));
    }

    @Test
    void refusAvecMotifRenvoieEnBrouillon() {
        Utilisateur tuteur = user("tuteur.altea");
        Offre o = offreService.creer(tuteur, form("Refus", user("resp.info").getFiliere().getId(), 1));
        offreService.soumettre(tuteur, o.getId());
        assertThrows(RegleMetierException.class, () -> offreService.refuser(user("resp.info"), o.getId(), " "));
        offreService.refuser(user("resp.info"), o.getId(), "Trop vague");
        assertEquals(StatutOffre.BROUILLON, o.getStatut());
        assertEquals("Trop vague", o.getMotifRefus());
    }

    @Test
    void modificationSeulementEnBrouillon() {
        Offre o = offrePubliee("Figée", 1);
        assertThrows(RegleMetierException.class,
                () -> offreService.modifier(user("tuteur.altea"), o.getId(), form("Autre", o.getFiliere().getId(), 1)));
    }

    @Test
    void modificationEnBrouillon() {
        Utilisateur tuteur = user("tuteur.altea");
        Offre o = offreService.creer(tuteur, form("Avant", user("resp.info").getFiliere().getId(), 1));
        offreService.modifier(tuteur, o.getId(), form("Après", o.getFiliere().getId(), 3));
        assertEquals("Après", o.getTitre());
        assertEquals(3, o.getNombrePostes());
    }

    @Test
    void unTuteurNeToucheQuAuxOffresDeSonEntreprise() {
        Offre o = offreParTitre("Assistant DevOps"); // Boréal Conseil
        Utilisateur altea = user("tuteur.altea");
        assertThrows(AccessDeniedException.class, () -> offreService.consulter(altea, o.getId()));
        assertThrows(AccessDeniedException.class, () -> offreService.soumettre(altea, o.getId()));
    }

    @Test
    void unResponsableNeVoitQueSaFiliere() {
        Offre gestion = offreParTitre("Assistant contrôle de gestion");
        assertThrows(AccessDeniedException.class, () -> offreService.consulter(user("resp.info"), gestion.getId()));
        assertThrows(AccessDeniedException.class, () -> offreService.publier(user("resp.info"), gestion.getId()));
        assertTrue(offreService.offresDeLaFiliere(user("resp.info")).stream().noneMatch(o -> o.getFiliere().getNom().equals("Gestion")));
    }

    @Test
    void unResponsableNeVoitPasLesBrouillons() {
        Offre brouillon = offreParTitre("Testeur logiciel (brouillon)");
        assertThrows(AccessDeniedException.class, () -> offreService.consulter(user("resp.info"), brouillon.getId()));
    }

    @Test
    void rolesIncorrects() {
        assertThrows(AccessDeniedException.class, () -> offreService.offresDeLEntreprise(user("lea.martin")));
        assertThrows(AccessDeniedException.class, () -> offreService.creer(user("lea.martin"), form("x", 1L, 1)));
        assertThrows(AccessDeniedException.class, () -> offreService.publier(user("tuteur.altea"), 1L));
    }

    @Test
    void rechercheParMotCleEtLieu() {
        Utilisateur lea = user("lea.martin");
        assertEquals(2, offreService.rechercher(lea, null, null).size());
        assertEquals(1, offreService.rechercher(lea, "web", "").size());
        assertEquals(1, offreService.rechercher(lea, "", "paris").size());
        assertEquals(0, offreService.rechercher(lea, "web", "paris").size());
        // les offres de l'autre filière n'apparaissent jamais
        assertTrue(offreService.rechercher(lea, "gestion", "").isEmpty());
    }

    @Test
    void offreInexistante() {
        assertThrows(RessourceIntrouvableException.class, () -> offreService.charger(99999L));
    }
}
