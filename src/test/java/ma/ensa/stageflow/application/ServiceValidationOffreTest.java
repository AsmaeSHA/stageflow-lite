package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import ma.ensa.stageflow.domaine.HistoriqueStatut;
import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.domaine.TypeObjet;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ServiceValidationOffreTest {

    private static final long O2_SOUMISE = 2L;

    @Autowired
    private ServiceValidationOffre service;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private HistoriqueStatutRepository historiques;

    // T-US03-07 — CA-1, EF-02
    @Test
    void listeLesSeulesOffresSoumisesDeSaFiliere() {
        assertThat(service.lister("resp.gi")).extracting(OffreAValider::id).containsExactly(O2_SOUMISE);
        assertThat(service.lister("resp.gind")).isEmpty();
    }

    // T-US03-08 — CA-1, RG-02
    @Test
    void historiseLaPublication() {
        int avant = historiqueDeO2().size();
        Instant debut = Instant.now();

        service.publier(O2_SOUMISE, "resp.gi");

        assertThat(offres.findById(O2_SOUMISE).orElseThrow().getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        HistoriqueStatut entree = nouvelleEntree(avant);
        verifierEntree(entree, "PUBLIEE", debut);
        assertThat(entree.getMotif()).isNull();
    }

    // T-US03-09 — CA-2, RG-02
    @Test
    void historiseLeRefusAvecSonMotif() {
        int avant = historiqueDeO2().size();
        Instant debut = Instant.now();

        service.refuser(O2_SOUMISE, "Missions à préciser.", "resp.gi");

        assertThat(offres.findById(O2_SOUMISE).orElseThrow().getStatut()).isEqualTo(StatutOffre.BROUILLON);
        HistoriqueStatut entree = nouvelleEntree(avant);
        verifierEntree(entree, "BROUILLON", debut);
        assertThat(entree.getMotif()).isEqualTo("Missions à préciser.");
    }

    private List<HistoriqueStatut> historiqueDeO2() {
        return historiques.findAll().stream()
                .filter(h -> h.getObjetType() == TypeObjet.OFFRE && h.getObjetId() == O2_SOUMISE)
                .toList();
    }

    private HistoriqueStatut nouvelleEntree(int avant) {
        List<HistoriqueStatut> entrees = historiqueDeO2();
        assertThat(entrees).hasSize(avant + 1);
        return entrees.stream()
                .filter(h -> "SOUMISE".equals(h.getAncienStatut()))
                .findFirst().orElseThrow();
    }

    private static void verifierEntree(HistoriqueStatut entree, String nouveauStatut, Instant debut) {
        assertThat(entree.getNouveauStatut()).isEqualTo(nouveauStatut);
        assertThat(entree.getAuteur().getIdentifiant()).isEqualTo("resp.gi");
        assertThat(entree.getDateHeure()).isBetween(debut, Instant.now());
    }
}
