package com.stageflow.service;

import com.stageflow.domain.StatutOffre;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TableauDeBordTest {
    @Test
    void tauxDePlacement() {
        TableauDeBord t = new TableauDeBord(null, Map.of(StatutOffre.PUBLIEE, 2L), 5, 1, 4);
        assertEquals(25.0, t.tauxPlacement(), 0.001);
    }

    @Test
    void tauxNulSansEtudiant() {
        assertEquals(0.0, new TableauDeBord(null, Map.of(), 0, 0, 0).tauxPlacement());
    }
}
