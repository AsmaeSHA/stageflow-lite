package ma.ensa.stageflow.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class UtilisateurTest {

    private final Filiere filiere = new Filiere("TEST", "Filière de test");
    private final Entreprise entreprise = new Entreprise("Entreprise de test");

    // T-US01-01 — invariant rôle / filière
    @ParameterizedTest
    @EnumSource(value = Role.class, names = {"ETUDIANT", "RESPONSABLE"})
    void refuseUnEtudiantOuUnResponsableSansFiliere(Role role) {
        assertThatThrownBy(() -> creer(role, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // T-US01-02 — invariant rôle / entreprise
    @Test
    void refuseUnTuteurSansEntreprise() {
        assertThatThrownBy(() -> creer(Role.TUTEUR, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // T-US01-03 — invariant : rattachement interdit au rôle
    @Test
    void refuseUnRattachementInterditAuRole() {
        assertThatThrownBy(() -> creer(Role.TUTEUR, filiere, entreprise))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> creer(Role.ETUDIANT, filiere, entreprise))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> creer(Role.RESPONSABLE, filiere, entreprise))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // T-US01-04 — invariant : rattachements valides
    @Test
    void accepteLesRattachementsValides() {
        assertThat(creer(Role.ETUDIANT, filiere, null).getFiliere()).isSameAs(filiere);
        assertThat(creer(Role.RESPONSABLE, filiere, null).getFiliere()).isSameAs(filiere);
        assertThat(creer(Role.TUTEUR, null, entreprise).getEntreprise()).isSameAs(entreprise);
    }

    private static Utilisateur creer(Role role, Filiere filiere, Entreprise entreprise) {
        return new Utilisateur("compte.test", "empreinte", "Compte de test", role, filiere, entreprise);
    }
}
