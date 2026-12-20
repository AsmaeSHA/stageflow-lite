package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Map;
import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.domaine.StatutOffre;
import org.junit.jupiter.api.Test;

class TableauDeBordTest {

    private static TableauDeBord tableau(long etudiants, long places, Map<StatutCandidature, Long> candidatures) {
        return new TableauDeBord("GI", "Génie informatique",
                Map.of(StatutOffre.PUBLIEE, 1L), candidatures, etudiants, places);
    }

    // T-US08-01 — CA-2
    @Test
    void calculeLeTauxPlacement() {
        TableauDeBord tableau = tableau(3, 1, Map.of());

        assertThat(tableau.tauxPlacement()).isCloseTo(1.0 / 3.0, within(1e-9));
    }

    // T-US08-02 — CA-2 (cas limite)
    @Test
    void tauxNulSansEtudiant() {
        TableauDeBord tableau = tableau(0, 0, Map.of());

        assertThat(tableau.tauxPlacement()).isZero();
    }

    // T-US08-03 — CA-2
    @Test
    void tauxCentPourCentQuandTousSontPlaces() {
        TableauDeBord tableau = tableau(3, 3, Map.of());

        assertThat(tableau.tauxPlacement()).isEqualTo(1.0);
    }

    // T-US08-04 — CA-1
    @Test
    void totalDesCandidaturesEgalLaSommeDesStatuts() {
        TableauDeBord tableau = tableau(3, 1, Map.of(
                StatutCandidature.SOUMISE, 2L,
                StatutCandidature.EN_ETUDE, 2L,
                StatutCandidature.RETENUE, 1L,
                StatutCandidature.REFUSEE, 1L,
                StatutCandidature.ACCEPTEE, 1L,
                StatutCandidature.RETIREE, 1L));

        assertThat(tableau.totalCandidatures()).isEqualTo(8L);
    }
}
