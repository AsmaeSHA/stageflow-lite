package ma.ensa.stageflow.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.test.util.ReflectionTestUtils;

class CandidatureDecisionTest {

    private static final String PAS_DE_POSTE = "Cette offre n'a plus de poste disponible.";
    private static final String PAS_RETENUE = "Seule une candidature retenue peut être acceptée.";
    private static final String PAS_RETIRABLE = "Cette candidature ne peut pas être retirée.";

    private final Filiere filiere = filiere();
    private final Utilisateur etudiant =
            new Utilisateur("etu.test", "empreinte", "Étudiant de test", Role.ETUDIANT, filiere, null);

    // T-US07-01 — CA-1, CA-2
    @Test
    void accepteUneCandidatureRetenue() {
        Offre offre = offre(2);
        Candidature candidature = candidature(offre, StatutCandidature.RETENUE);

        candidature.accepter();

        assertThat(candidature.getStatut()).isEqualTo(StatutCandidature.ACCEPTEE);
        assertThat(offre.getPostesAttribues()).isEqualTo(1);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
    }

    // T-US07-02 — CA-2
    @Test
    void pourvoitLOffreAuDernierPoste() {
        Offre offre = offre(1);

        candidature(offre, StatutCandidature.RETENUE).accepter();

        assertThat(offre.getPostesAttribues()).isEqualTo(1);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.POURVUE);
    }

    // T-US07-03 — CA-3, invariant postes attribués
    @Test
    void refuseSansPosteDisponible() {
        Offre offre = offre(1);
        Candidature candidature = candidature(offre, StatutCandidature.RETENUE);
        ReflectionTestUtils.setField(offre, "postesAttribues", 1);
        ReflectionTestUtils.setField(offre, "statut", StatutOffre.POURVUE);

        assertThatThrownBy(candidature::accepter)
                .isInstanceOf(RegleMetierException.class)
                .hasMessage(PAS_DE_POSTE);

        assertThat(candidature.getStatut()).isEqualTo(StatutCandidature.RETENUE);
        assertThat(offre.getPostesAttribues()).isEqualTo(1);
    }

    // T-US07-04 — CA-5, RG-01
    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, mode = EnumSource.Mode.EXCLUDE, names = "RETENUE")
    void refuseDAccepterHorsRetenue(StatutCandidature statut) {
        Offre offre = offre(1);
        Candidature candidature = candidature(offre, statut);

        assertThatThrownBy(candidature::accepter)
                .isInstanceOf(RegleMetierException.class)
                .hasMessage(PAS_RETENUE);

        assertThat(candidature.getStatut()).isEqualTo(statut);
        assertThat(offre.getPostesAttribues()).isZero();
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
    }

    // T-US07-05 — CA-4
    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"SOUMISE", "EN_ETUDE"})
    void retireUneCandidatureSoumiseOuEnEtude(StatutCandidature statut) {
        Candidature candidature = candidature(offre(1), statut);

        candidature.retirer();

        assertThat(candidature.getStatut()).isEqualTo(StatutCandidature.RETIREE);
    }

    // T-US07-06 — CA-4, RG-01
    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"RETENUE", "ACCEPTEE", "REFUSEE", "RETIREE"})
    void refuseLeRetraitManuel(StatutCandidature statut) {
        Candidature candidature = candidature(offre(1), statut);

        assertThatThrownBy(candidature::retirer)
                .isInstanceOf(RegleMetierException.class)
                .hasMessage(PAS_RETIRABLE);

        assertThat(candidature.getStatut()).isEqualTo(statut);
    }

    // T-US07-07 — CA-1
    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"SOUMISE", "EN_ETUDE", "RETENUE"})
    void retireAutomatiquementLesActives(StatutCandidature statut) {
        Candidature candidature = candidature(offre(1), statut);

        candidature.retirerAutomatiquement();

        assertThat(candidature.getStatut()).isEqualTo(StatutCandidature.RETIREE);
    }

    // T-US07-08 — RG-01
    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"ACCEPTEE", "REFUSEE", "RETIREE"})
    void neRetirePasAutomatiquementUnEtatFinal(StatutCandidature statut) {
        Candidature candidature = candidature(offre(1), statut);

        assertThatThrownBy(candidature::retirerAutomatiquement).isInstanceOf(RegleMetierException.class);

        assertThat(candidature.getStatut()).isEqualTo(statut);
    }

    // T-US07-09 — RG-01
    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, names = {"BROUILLON", "SOUMISE"})
    void nAttribueUnPosteQueSurUneOffrePubliee(StatutOffre statut) {
        Offre offre = offre(1);
        ReflectionTestUtils.setField(offre, "statut", statut);

        assertThatThrownBy(offre::attribuerPoste).isInstanceOf(RegleMetierException.class);

        assertThat(offre.getPostesAttribues()).isZero();
        assertThat(offre.getStatut()).isEqualTo(statut);
    }

    private static Filiere filiere() {
        Filiere filiere = new Filiere("GI", "Filière GI");
        ReflectionTestUtils.setField(filiere, "id", 1L);
        return filiere;
    }

    private Offre offre(int postes) {
        Offre offre = Offre.creer("Titre", "Description", filiere, 8, "Rabat", postes,
                new Entreprise("Entreprise de test"));
        offre.soumettre();
        offre.publier();
        return offre;
    }

    private Candidature candidature(Offre offre, StatutCandidature statut) {
        Candidature candidature = Candidature.soumettre(etudiant, offre, "Lettre fictive.", List.of());
        ReflectionTestUtils.setField(candidature, "statut", statut);
        return candidature;
    }
}
