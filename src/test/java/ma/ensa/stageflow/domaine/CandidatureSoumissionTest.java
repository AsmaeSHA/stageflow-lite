package ma.ensa.stageflow.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

class CandidatureSoumissionTest {

    private static final String LETTRE = "Lettre de motivation fictive.";
    private static final String DEJA_ACCEPTE =
            "Vous avez déjà accepté un stage : vous ne pouvez plus candidater.";
    private static final String DEJA_CANDIDATE = "Vous avez déjà candidaté à cette offre.";
    private static final String LIMITE = "Vous avez déjà 5 candidatures actives (maximum).";

    private final Filiere filiere = filiere(1L, "GI");
    private final Utilisateur etudiant =
            new Utilisateur("etu.test", "empreinte", "Étudiant de test", Role.ETUDIANT, filiere, null);
    private final Offre offre = offre(1L, StatutOffre.PUBLIEE, filiere);

    // T-US05-01 — CA-1
    @Test
    void creeUneCandidatureSoumise() {
        Candidature candidature = Candidature.soumettre(etudiant, offre, LETTRE, List.of());

        assertThat(candidature.getStatut()).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(candidature.getEtudiant()).isSameAs(etudiant);
        assertThat(candidature.getOffre()).isSameAs(offre);
        assertThat(candidature.getLettreMotivation()).isEqualTo(LETTRE);
    }

    // T-US05-02 — CA-3, RG-03
    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, names = {"BROUILLON", "SOUMISE", "POURVUE"})
    void refuseUneOffreNonPubliee(StatutOffre statut) {
        refuser(etudiant, offre(1L, statut, filiere), LETTRE);
    }

    // T-US05-03 — CA-3, RG-03
    @Test
    void refuseUneOffreDUneAutreFiliere() {
        refuser(etudiant, offre(1L, StatutOffre.PUBLIEE, filiere(2L, "GIND")), LETTRE);
    }

    // T-US05-04 — CA-3
    @ParameterizedTest
    @EnumSource(value = Role.class, names = {"TUTEUR", "RESPONSABLE"})
    void refuseUnAuteurNonEtudiant(Role role) {
        boolean tuteur = role == Role.TUTEUR;
        Utilisateur auteur = new Utilisateur("autre.test", "empreinte", "Autre", role,
                tuteur ? null : filiere, tuteur ? new Entreprise("Entreprise de test") : null);

        refuser(auteur, offre, LETTRE);
    }

    // T-US05-05 — EF-06
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void exigeUneLettre(String lettre) {
        refuser(etudiant, offre, lettre);
    }

    // T-US05-06 — Q-16
    @Test
    void limiteLaLettreA4000Caracteres() {
        refuser(etudiant, offre, "a".repeat(4001));
        assertThatCode(() -> Candidature.soumettre(etudiant, offre, "a".repeat(4000), List.of()))
                .doesNotThrowAnyException();
    }

    // T-US05-07 — CA-2
    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, mode = EnumSource.Mode.EXCLUDE, names = "ACCEPTEE")
    void refuseUneSecondeCandidatureALaMemeOffre(StatutCandidature statut) {
        List<Candidature> existantes = List.of(candidature(offre, statut));

        refuserAvecMessage(existantes, DEJA_CANDIDATE);
    }

    // T-US05-08 — CA-2
    @Test
    void refuseUneSixiemeCandidatureActive() {
        List<Candidature> existantes = surDAutresOffres(StatutCandidature.SOUMISE, StatutCandidature.SOUMISE,
                StatutCandidature.EN_ETUDE, StatutCandidature.EN_ETUDE, StatutCandidature.RETENUE);

        refuserAvecMessage(existantes, LIMITE);
    }

    // T-US05-09 — Q-6
    @Test
    void ignoreLesCandidaturesInactives() {
        List<Candidature> existantes = surDAutresOffres(StatutCandidature.SOUMISE, StatutCandidature.SOUMISE,
                StatutCandidature.EN_ETUDE, StatutCandidature.RETENUE, StatutCandidature.REFUSEE,
                StatutCandidature.REFUSEE, StatutCandidature.RETIREE);

        Candidature candidature = Candidature.soumettre(etudiant, offre, LETTRE, existantes);

        assertThat(candidature.getStatut()).isEqualTo(StatutCandidature.SOUMISE);
    }

    // T-US05-10 — CA-4
    @Test
    void refuseApresUnStageAccepte() {
        refuserAvecMessage(surDAutresOffres(StatutCandidature.ACCEPTEE), DEJA_ACCEPTE);
    }

    // T-US05-11 — Q-6
    @ParameterizedTest
    @CsvSource({
            "SOUMISE, true",
            "EN_ETUDE, true",
            "RETENUE, true",
            "REFUSEE, false",
            "ACCEPTEE, false",
            "RETIREE, false"
    })
    void qualifieChaqueStatut(StatutCandidature statut, boolean active) {
        assertThat(statut.estActive()).isEqualTo(active);
    }

    // T-US05-12 — CA-4, plan §5
    @Test
    void signaleDAbordLeStageAccepte() {
        List<Candidature> existantes = new ArrayList<>(surDAutresOffres(StatutCandidature.ACCEPTEE));
        existantes.add(candidature(offre, StatutCandidature.RETIREE));

        refuserAvecMessage(existantes, DEJA_ACCEPTE);
    }

    private static void refuser(Utilisateur auteur, Offre cible, String lettre) {
        List<Candidature> aucune = List.of();

        assertThatThrownBy(() -> Candidature.soumettre(auteur, cible, lettre, aucune))
                .isInstanceOf(RegleMetierException.class);
    }

    private void refuserAvecMessage(List<Candidature> existantes, String message) {
        assertThatThrownBy(() -> Candidature.soumettre(etudiant, offre, LETTRE, existantes))
                .isInstanceOf(RegleMetierException.class)
                .hasMessage(message);
    }

    private List<Candidature> surDAutresOffres(StatutCandidature... statuts) {
        List<Candidature> existantes = new ArrayList<>();
        for (StatutCandidature statut : statuts) {
            Offre autre = offre(100L + existantes.size(), StatutOffre.PUBLIEE, filiere);
            existantes.add(candidature(autre, statut));
        }
        return existantes;
    }

    private Candidature candidature(Offre cible, StatutCandidature statut) {
        Candidature candidature = new Candidature();
        ReflectionTestUtils.setField(candidature, "etudiant", etudiant);
        ReflectionTestUtils.setField(candidature, "offre", cible);
        ReflectionTestUtils.setField(candidature, "statut", statut);
        return candidature;
    }

    private static Filiere filiere(Long id, String code) {
        Filiere filiere = new Filiere(code, "Filière " + code);
        ReflectionTestUtils.setField(filiere, "id", id);
        return filiere;
    }

    private static Offre offre(Long id, StatutOffre statut, Filiere filiereCiblee) {
        Offre offre = new Offre();
        ReflectionTestUtils.setField(offre, "id", id);
        ReflectionTestUtils.setField(offre, "statut", statut);
        ReflectionTestUtils.setField(offre, "filiereCiblee", filiereCiblee);
        return offre;
    }
}
