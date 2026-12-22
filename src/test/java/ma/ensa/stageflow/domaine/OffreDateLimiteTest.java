package ma.ensa.stageflow.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/** Date limite de candidature d'une offre (US-09). */
class OffreDateLimiteTest {

    private static final LocalDate JOUR = LocalDate.of(2020, 6, 15);

    private static Offre brouillon() {
        return Offre.creer("Titre", "Description", new Filiere("GI", "Génie informatique"), 8, "Rabat", 1,
                new Entreprise("Entreprise de test"));
    }

    private static void amener(Offre offre, StatutOffre statut) {
        offre.soumettre();
        if (statut != StatutOffre.SOUMISE) {
            offre.publier();
        }
        if (statut == StatutOffre.POURVUE) {
            offre.attribuerPoste();
        }
    }

    // T-US09-01 — CA-2, CA-4
    @ParameterizedTest
    @CsvSource({"2020-06-14, true", "2020-06-15, false", "2020-06-16, false"})
    void nEstDepasseeQuAPartirDuLendemain(LocalDate dateLimite, boolean depassee) {
        Offre offre = brouillon();
        offre.fixerDateLimite(dateLimite);

        assertThat(offre.dateLimiteDepassee(JOUR)).isEqualTo(depassee);
    }

    // T-US09-02 — CA-4
    @Test
    void nEstJamaisDepasseeSansDate() {
        Offre offre = brouillon();

        assertThat(offre.getDateLimiteCandidature()).isNull();
        assertThat(offre.dateLimiteDepassee(LocalDate.MAX)).isFalse();
    }

    // T-US09-03 — CA-1
    @Test
    void fixeChangeEtVideLaDateDUnBrouillon() {
        Offre offre = brouillon();

        offre.fixerDateLimite(JOUR.minusYears(1));
        assertThat(offre.getDateLimiteCandidature()).isEqualTo(JOUR.minusYears(1));
        offre.fixerDateLimite(JOUR);
        assertThat(offre.getDateLimiteCandidature()).isEqualTo(JOUR);
        offre.fixerDateLimite(null);
        assertThat(offre.getDateLimiteCandidature()).isNull();
    }

    // T-US09-04 — CA-1, RG-01
    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, names = {"SOUMISE", "PUBLIEE", "POURVUE"})
    void refuseDeFixerLaDateHorsBrouillon(StatutOffre statut) {
        Offre offre = brouillon();
        offre.fixerDateLimite(JOUR);
        amener(offre, statut);

        assertThatThrownBy(() -> offre.fixerDateLimite(JOUR.plusDays(1)))
                .isInstanceOf(RegleMetierException.class);
        assertThat(offre.getDateLimiteCandidature()).isEqualTo(JOUR);
        assertThat(offre.getStatut()).isEqualTo(statut);
    }
}
