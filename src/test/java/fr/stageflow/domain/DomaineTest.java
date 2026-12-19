package fr.stageflow.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DomaineTest {
    @Test
    void cycleDeVieOffre() {
        assertThat(StatutOffre.BROUILLON.peutPasserA(StatutOffre.SOUMISE)).isTrue();
        assertThat(StatutOffre.SOUMISE.peutPasserA(StatutOffre.PUBLIEE)).isTrue();
        assertThat(StatutOffre.SOUMISE.peutPasserA(StatutOffre.BROUILLON)).isTrue(); // refus
        assertThat(StatutOffre.PUBLIEE.peutPasserA(StatutOffre.POURVUE)).isTrue();
    }

    @Test
    void passagesInterditsOffre() {
        assertThat(StatutOffre.BROUILLON.peutPasserA(StatutOffre.PUBLIEE)).isFalse();
        assertThat(StatutOffre.BROUILLON.peutPasserA(StatutOffre.POURVUE)).isFalse();
        assertThat(StatutOffre.PUBLIEE.peutPasserA(StatutOffre.BROUILLON)).isFalse();
        assertThat(StatutOffre.PUBLIEE.peutPasserA(StatutOffre.SOUMISE)).isFalse();
        assertThat(StatutOffre.POURVUE.suivants()).isEmpty();
    }

    @Test
    void cycleCandidature() {
        assertThat(StatutCandidature.SOUMISE.peutPasserA(StatutCandidature.EN_ETUDE)).isTrue();
        assertThat(StatutCandidature.EN_ETUDE.peutPasserA(StatutCandidature.RETENUE)).isTrue();
        assertThat(StatutCandidature.EN_ETUDE.peutPasserA(StatutCandidature.REFUSEE)).isTrue();
        assertThat(StatutCandidature.RETENUE.peutPasserA(StatutCandidature.ACCEPTEE)).isTrue();
        assertThat(StatutCandidature.SOUMISE.peutPasserA(StatutCandidature.RETENUE)).isFalse();
        assertThat(StatutCandidature.SOUMISE.peutPasserA(StatutCandidature.REFUSEE)).isFalse();
        assertThat(StatutCandidature.RETENUE.peutPasserA(StatutCandidature.RETIREE)).isTrue();
        assertThat(StatutCandidature.REFUSEE.suivants()).isEmpty();
    }

    @Test
    void statutsActifs() {
        assertThat(StatutCandidature.SOUMISE.isActive()).isTrue();
        assertThat(StatutCandidature.EN_ETUDE.isActive()).isTrue();
        assertThat(StatutCandidature.RETENUE.isActive()).isTrue();
        assertThat(StatutCandidature.REFUSEE.isActive()).isFalse();
        assertThat(StatutCandidature.ACCEPTEE.isActive()).isFalse();
        assertThat(StatutCandidature.RETIREE.isActive()).isFalse();
    }

    private Offre offre(int postes) {
        return new Offre("t", "d", new Filiere("F"), new Entreprise("E"), null, 10, "Lyon", postes);
    }

    @Test
    void nouvelleOffreEstBrouillon() {
        assertThat(offre(2).getStatut()).isEqualTo(StatutOffre.BROUILLON);
    }

    @Test
    void attributionDecomptePostes() {
        Offre o = offre(2);
        o.attribuerUnPoste();
        assertThat(o.getPostesRestants()).isEqualTo(1);
        o.attribuerUnPoste();
        assertThat(o.getPostesRestants()).isZero();
        assertThatThrownBy(o::attribuerUnPoste).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void modification() {
        Offre o = offre(1);
        o.modifier("t2", "d2", new Filiere("G"), 5, "Paris", 3);
        assertThat(o.getTitre()).isEqualTo("t2");
        assertThat(o.getLieu()).isEqualTo("Paris");
        assertThat(o.getNombrePostes()).isEqualTo(3);
    }
}
