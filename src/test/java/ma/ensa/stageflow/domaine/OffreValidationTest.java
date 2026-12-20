package ma.ensa.stageflow.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

class OffreValidationTest {

    // T-US03-01 — CA-1
    @Test
    void publieUneOffreSoumise() {
        Offre offre = offre(StatutOffre.SOUMISE);

        offre.publier();

        assertThat(offre.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
    }

    // T-US03-02 — CA-2
    @Test
    void rameneEnBrouillonUneOffreRefusee() {
        Offre offre = offre(StatutOffre.SOUMISE);

        offre.refuser("Missions à préciser.");

        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
    }

    // T-US03-03 — CA-3, RG-01
    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, names = {"BROUILLON", "PUBLIEE", "POURVUE"})
    void refuseDePublierUneOffreNonSoumise(StatutOffre statut) {
        Offre offre = offre(statut);

        assertThatThrownBy(offre::publier).isInstanceOf(RegleMetierException.class);
        assertThat(offre.getStatut()).isEqualTo(statut);
    }

    // T-US03-04 — CA-3, RG-01
    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, names = {"BROUILLON", "PUBLIEE", "POURVUE"})
    void refuseDeRefuserUneOffreNonSoumise(StatutOffre statut) {
        Offre offre = offre(statut);

        assertThatThrownBy(() -> offre.refuser("Motif")).isInstanceOf(RegleMetierException.class);
        assertThat(offre.getStatut()).isEqualTo(statut);
    }

    // T-US03-05 — CA-2
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void exigeUnMotif(String motif) {
        Offre offre = offre(StatutOffre.SOUMISE);

        assertThatThrownBy(() -> offre.refuser(motif)).isInstanceOf(RegleMetierException.class);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.SOUMISE);
    }

    // T-US03-06 — Q-16
    @Test
    void limiteLeMotifA500Caracteres() {
        Offre tropLong = offre(StatutOffre.SOUMISE);
        String motif501 = "a".repeat(501);

        assertThatThrownBy(() -> tropLong.refuser(motif501)).isInstanceOf(RegleMetierException.class);
        assertThat(tropLong.getStatut()).isEqualTo(StatutOffre.SOUMISE);
        assertThatCode(() -> offre(StatutOffre.SOUMISE).refuser("a".repeat(500)))
                .doesNotThrowAnyException();
    }

    private static Offre offre(StatutOffre statut) {
        Offre offre = new Offre();
        ReflectionTestUtils.setField(offre, "statut", statut);
        return offre;
    }
}
