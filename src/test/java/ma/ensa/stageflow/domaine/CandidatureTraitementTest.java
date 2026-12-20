package ma.ensa.stageflow.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.test.util.ReflectionTestUtils;

class CandidatureTraitementTest {

    private final Offre offre = offre(1, 0);

    // T-US06-01 — CA-1
    @Test
    void metEnEtudeUneCandidatureSoumise() {
        Candidature candidature = candidature(StatutCandidature.SOUMISE);

        candidature.mettreEnEtude();

        assertThat(candidature.getStatut()).isEqualTo(StatutCandidature.EN_ETUDE);
    }

    // T-US06-02 — CA-1
    @Test
    void retientUneCandidatureEnEtude() {
        Candidature candidature = candidature(StatutCandidature.EN_ETUDE);

        candidature.retenir();

        assertThat(candidature.getStatut()).isEqualTo(StatutCandidature.RETENUE);
    }

    // T-US06-03 — CA-2
    @Test
    void refuseUneCandidatureEnEtude() {
        Candidature candidature = candidature(StatutCandidature.EN_ETUDE);

        candidature.refuser();

        assertThat(candidature.getStatut()).isEqualTo(StatutCandidature.REFUSEE);
    }

    // T-US06-04 — CA-2
    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, mode = EnumSource.Mode.EXCLUDE, names = "SOUMISE")
    void refuseDeMettreEnEtudeHorsSoumise(StatutCandidature depart) {
        Candidature candidature = candidature(depart);

        assertThatThrownBy(candidature::mettreEnEtude).isInstanceOf(RegleMetierException.class);

        assertThat(candidature.getStatut()).isEqualTo(depart);
    }

    // T-US06-05 — CA-2
    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, mode = EnumSource.Mode.EXCLUDE, names = "EN_ETUDE")
    void refuseDeRetenirHorsEnEtude(StatutCandidature depart) {
        Candidature candidature = candidature(depart);

        assertThatThrownBy(candidature::retenir).isInstanceOf(RegleMetierException.class);

        assertThat(candidature.getStatut()).isEqualTo(depart);
    }

    // T-US06-06 — CA-2
    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, mode = EnumSource.Mode.EXCLUDE, names = "EN_ETUDE")
    void refuseDeRefuserHorsEnEtude(StatutCandidature depart) {
        Candidature candidature = candidature(depart);

        assertThatThrownBy(candidature::refuser).isInstanceOf(RegleMetierException.class);

        assertThat(candidature.getStatut()).isEqualTo(depart);
    }

    // T-US06-07 — Q-9, invariants
    @Test
    void laisseLOffreInchangee() {
        Candidature premiere = candidature(StatutCandidature.EN_ETUDE);
        Candidature seconde = candidature(StatutCandidature.EN_ETUDE);

        premiere.retenir();
        seconde.retenir();

        assertThat(premiere.getStatut()).isEqualTo(StatutCandidature.RETENUE);
        assertThat(seconde.getStatut()).isEqualTo(StatutCandidature.RETENUE);
        assertThat(offre.getNombrePostes()).isEqualTo(1);
        assertThat(offre.getPostesAttribues()).isZero();
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
    }

    private Candidature candidature(StatutCandidature statut) {
        Candidature candidature = new Candidature();
        ReflectionTestUtils.setField(candidature, "offre", offre);
        ReflectionTestUtils.setField(candidature, "statut", statut);
        return candidature;
    }

    private static Offre offre(int nombrePostes, int postesAttribues) {
        Offre offre = new Offre();
        ReflectionTestUtils.setField(offre, "statut", StatutOffre.PUBLIEE);
        ReflectionTestUtils.setField(offre, "nombrePostes", nombrePostes);
        ReflectionTestUtils.setField(offre, "postesAttribues", postesAttribues);
        return offre;
    }
}
