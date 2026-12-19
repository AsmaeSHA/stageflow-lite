package com.stageflow.service;

import com.stageflow.domain.*;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StatutsTest {

    @Test
    void cycleDeVieOffre() {
        assertTrue(StatutOffre.BROUILLON.peutPasserA(StatutOffre.SOUMISE));
        assertTrue(StatutOffre.SOUMISE.peutPasserA(StatutOffre.PUBLIEE));
        assertTrue(StatutOffre.SOUMISE.peutPasserA(StatutOffre.BROUILLON));
        assertTrue(StatutOffre.PUBLIEE.peutPasserA(StatutOffre.POURVUE));
    }

    @Test
    void passagesInterditsOffre() {
        assertFalse(StatutOffre.BROUILLON.peutPasserA(StatutOffre.PUBLIEE));
        assertFalse(StatutOffre.BROUILLON.peutPasserA(StatutOffre.POURVUE));
        assertFalse(StatutOffre.PUBLIEE.peutPasserA(StatutOffre.BROUILLON));
        assertTrue(StatutOffre.POURVUE.suivants().isEmpty());
    }

    @Test
    void transitionsCandidature() {
        assertTrue(StatutCandidature.SOUMISE.peutPasserA(StatutCandidature.EN_ETUDE));
        assertTrue(StatutCandidature.EN_ETUDE.peutPasserA(StatutCandidature.RETENUE));
        assertTrue(StatutCandidature.EN_ETUDE.peutPasserA(StatutCandidature.REFUSEE));
        assertTrue(StatutCandidature.RETENUE.peutPasserA(StatutCandidature.ACCEPTEE));
        assertFalse(StatutCandidature.SOUMISE.peutPasserA(StatutCandidature.RETENUE));
        assertFalse(StatutCandidature.REFUSEE.peutPasserA(StatutCandidature.EN_ETUDE));
        assertFalse(StatutCandidature.RETENUE.peutPasserA(StatutCandidature.REFUSEE));
    }

    @Test
    void candidaturesActives() {
        assertTrue(StatutCandidature.SOUMISE.isActive());
        assertTrue(StatutCandidature.EN_ETUDE.isActive());
        assertTrue(StatutCandidature.RETENUE.isActive());
        assertFalse(StatutCandidature.REFUSEE.isActive());
        assertFalse(StatutCandidature.ACCEPTEE.isActive());
        assertFalse(StatutCandidature.RETIREE.isActive());
    }
}
