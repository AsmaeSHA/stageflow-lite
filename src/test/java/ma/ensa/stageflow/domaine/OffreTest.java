package ma.ensa.stageflow.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.test.util.ReflectionTestUtils;

class OffreTest {

    private static final Filiere GI = new Filiere("GI", "Génie informatique");
    private static final Filiere GIND = new Filiere("GIND", "Génie industriel");
    private static final Entreprise ATLAS = new Entreprise("Atlas Logiciel");

    /** Les 6 champs saisis par le tuteur. */
    record Saisie(String titre, String description, Filiere filiere, Integer dureeSemaines, String lieu,
                  Integer nombrePostes) {

        static Saisie valide() {
            return new Saisie("Refonte d'un intranet", "Description de l'offre", GI, 12, "Rabat", 2);
        }

        Saisie avecTitre(String valeur) {
            return new Saisie(valeur, description, filiere, dureeSemaines, lieu, nombrePostes);
        }

        Saisie avecDescription(String valeur) {
            return new Saisie(titre, valeur, filiere, dureeSemaines, lieu, nombrePostes);
        }

        Saisie avecFiliere(Filiere valeur) {
            return new Saisie(titre, description, valeur, dureeSemaines, lieu, nombrePostes);
        }

        Saisie avecDuree(Integer valeur) {
            return new Saisie(titre, description, filiere, valeur, lieu, nombrePostes);
        }

        Saisie avecLieu(String valeur) {
            return new Saisie(titre, description, filiere, dureeSemaines, valeur, nombrePostes);
        }

        Saisie avecPostes(Integer valeur) {
            return new Saisie(titre, description, filiere, dureeSemaines, lieu, valeur);
        }
    }

    static Stream<Arguments> saisiesInvalides() {
        Saisie base = Saisie.valide();
        return Stream.of(
                Arguments.of("titre vide", base.avecTitre(" ")),
                Arguments.of("titre absent", base.avecTitre(null)),
                Arguments.of("titre de 151 caractères", base.avecTitre("x".repeat(151))),
                Arguments.of("description vide", base.avecDescription("")),
                Arguments.of("description de 4001 caractères", base.avecDescription("x".repeat(4001))),
                Arguments.of("lieu vide", base.avecLieu("")),
                Arguments.of("lieu de 101 caractères", base.avecLieu("x".repeat(101))),
                Arguments.of("durée à 0", base.avecDuree(0)),
                Arguments.of("durée absente", base.avecDuree(null)),
                Arguments.of("postes à 0", base.avecPostes(0)),
                Arguments.of("postes absents", base.avecPostes(null)),
                Arguments.of("filière absente", base.avecFiliere(null)));
    }

    private static Offre creer(Saisie s) {
        return Offre.creer(s.titre(), s.description(), s.filiere(), s.dureeSemaines(), s.lieu(),
                s.nombrePostes(), ATLAS);
    }

    private static Offre brouillon() {
        return creer(Saisie.valide());
    }

    private static void modifier(Offre offre, Saisie s) {
        offre.modifier(s.titre(), s.description(), s.filiere(), s.dureeSemaines(), s.lieu(), s.nombrePostes());
    }

    private static Offre avecStatut(StatutOffre statut) {
        Offre offre = brouillon();
        ReflectionTestUtils.setField(offre, "statut", statut);
        return offre;
    }

    // T-US02-01 — CA-1
    @Test
    void creeUneOffreEnBrouillon() {
        Offre offre = brouillon();

        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(offre.getPostesAttribues()).isZero();
        assertThat(offre.getEntreprise()).isSameAs(ATLAS);
        assertThat(offre.getTitre()).isEqualTo("Refonte d'un intranet");
        assertThat(offre.getFiliereCiblee()).isSameAs(GI);
        assertThat(offre.getDureeSemaines()).isEqualTo(12);
        assertThat(offre.getLieu()).isEqualTo("Rabat");
        assertThat(offre.getNombrePostes()).isEqualTo(2);
    }

    // T-US02-02 — CA-1, Q-15, Q-16
    @ParameterizedTest(name = "{0}")
    @MethodSource("saisiesInvalides")
    void refuseUneOffreAuxChampsInvalides(String cas, Saisie saisie) {
        assertThrows(RegleMetierException.class, () -> creer(saisie));
    }

    // T-US02-02 (suite) — CA-1, EF-02
    @Test
    void refuseUneOffreSansEntreprise() {
        Saisie s = Saisie.valide();
        assertThrows(RegleMetierException.class, () -> Offre.creer(s.titre(), s.description(), s.filiere(),
                s.dureeSemaines(), s.lieu(), s.nombrePostes(), null));
    }

    // T-US02-03 — CA-1, Q-8
    @Test
    void modifieLesSixChampsDUnBrouillon() {
        Offre offre = brouillon();

        modifier(offre, new Saisie("Nouveau titre", "Nouvelle description", GIND, 8, "Casablanca", 3));

        assertThat(offre.getTitre()).isEqualTo("Nouveau titre");
        assertThat(offre.getDescription()).isEqualTo("Nouvelle description");
        assertThat(offre.getFiliereCiblee()).isSameAs(GIND);
        assertThat(offre.getDureeSemaines()).isEqualTo(8);
        assertThat(offre.getLieu()).isEqualTo("Casablanca");
        assertThat(offre.getNombrePostes()).isEqualTo(3);
        assertThat(offre.getEntreprise()).isSameAs(ATLAS);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(offre.getPostesAttribues()).isZero();
    }

    // T-US02-04 — CA-1, donnees.md
    @ParameterizedTest(name = "{0}")
    @MethodSource("saisiesInvalides")
    void refuseUneModificationAuxChampsInvalides(String cas, Saisie saisie) {
        Offre offre = brouillon();

        assertThrows(RegleMetierException.class, () -> modifier(offre, saisie));

        Saisie initiale = Saisie.valide();
        assertThat(offre.getTitre()).isEqualTo(initiale.titre());
        assertThat(offre.getDescription()).isEqualTo(initiale.description());
        assertThat(offre.getFiliereCiblee()).isSameAs(initiale.filiere());
        assertThat(offre.getDureeSemaines()).isEqualTo(initiale.dureeSemaines());
        assertThat(offre.getLieu()).isEqualTo(initiale.lieu());
        assertThat(offre.getNombrePostes()).isEqualTo(initiale.nombrePostes());
    }

    // T-US02-05 — CA-2, RG-01
    @Test
    void soumetUnBrouillon() {
        Offre offre = brouillon();

        offre.soumettre();

        assertThat(offre.getStatut()).isEqualTo(StatutOffre.SOUMISE);
    }

    // T-US02-06 — CA-2, CA-3, RG-01
    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, names = {"SOUMISE", "PUBLIEE", "POURVUE"})
    void refuseLaModificationHorsBrouillon(StatutOffre statut) {
        Offre offre = avecStatut(statut);

        assertThrows(RegleMetierException.class,
                () -> modifier(offre, new Saisie("Autre titre", "Autre", GIND, 5, "Fès", 1)));

        assertThat(offre.getTitre()).isEqualTo("Refonte d'un intranet");
        assertThat(offre.getStatut()).isEqualTo(statut);
    }

    // T-US02-07 — CA-3, RG-01
    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, names = {"SOUMISE", "PUBLIEE", "POURVUE"})
    void refuseLaSoumissionHorsBrouillon(StatutOffre statut) {
        Offre offre = avecStatut(statut);

        assertThrows(RegleMetierException.class, offre::soumettre);

        assertThat(offre.getStatut()).isEqualTo(statut);
    }
}
