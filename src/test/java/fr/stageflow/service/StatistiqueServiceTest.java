package fr.stageflow.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StatistiqueServiceTest {
    @Test
    void tauxDePlacement() {
        assertThat(StatistiqueService.calculerTaux(1, 4)).isEqualTo(25.0);
        assertThat(StatistiqueService.calculerTaux(1, 3)).isEqualTo(33.3);
        assertThat(StatistiqueService.calculerTaux(0, 5)).isZero();
    }

    @Test
    void tauxSansEtudiant() {
        assertThat(StatistiqueService.calculerTaux(0, 0)).isZero();
    }
}
