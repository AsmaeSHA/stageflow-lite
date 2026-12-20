package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import ma.ensa.stageflow.domaine.Candidature;
import ma.ensa.stageflow.domaine.HistoriqueStatut;
import ma.ensa.stageflow.domaine.RegleMetierException;
import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.domaine.TypeObjet;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ServiceCandidatureTest {

    private static final String LETTRE = "Lettre de motivation fictive.";

    @Autowired
    private ServiceCandidature service;
    @Autowired
    private CandidatureRepository candidatures;
    @Autowired
    private HistoriqueStatutRepository historiques;

    // T-US05-13 — CA-3, EF-02
    @Test
    void listeLesOffresPublieesDeSaFiliere() {
        assertThat(service.listerOffres("etu.gi1")).extracting(OffreOuverte::id)
                .containsExactly(3L, 4L, 7L, 8L, 9L, 10L);
        assertThat(service.listerOffres("etu.gind1")).extracting(OffreOuverte::id).containsExactly(6L);
    }

    // T-US05-14 — CA-1, RG-02
    @Test
    void enregistreLaCandidatureEtSonHistorique() {
        long avant = historiques.count();
        Instant debut = Instant.now();

        service.candidater(9L, LETTRE, "etu.gi2");

        Candidature creee = candidatures.findAll().stream()
                .filter(c -> c.getOffre().getId() == 9L)
                .findFirst().orElseThrow();
        assertThat(creee.getEtudiant().getIdentifiant()).isEqualTo("etu.gi2");
        assertThat(creee.getStatut()).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(creee.getLettreMotivation()).isEqualTo(LETTRE);
        assertThat(historiques.count()).isEqualTo(avant + 1);
        HistoriqueStatut entree = historiques.findAll().stream()
                .filter(h -> h.getObjetType() == TypeObjet.CANDIDATURE && h.getObjetId().equals(creee.getId()))
                .findFirst().orElseThrow();
        assertThat(entree.getAncienStatut()).isNull();
        assertThat(entree.getNouveauStatut()).isEqualTo("SOUMISE");
        assertThat(entree.getAuteur().getIdentifiant()).isEqualTo("etu.gi2");
        assertThat(entree.getDateHeure()).isBetween(debut, Instant.now());
        assertThat(entree.getMotif()).isNull();
    }

    // T-US05-15 — CA-2, RG-02
    @Test
    void nEcritRienEnCasDeRefus() {
        long candidaturesAvant = candidatures.count();
        long historiquesAvant = historiques.count();

        assertThatThrownBy(() -> service.candidater(3L, LETTRE, "etu.gi2"))
                .isInstanceOf(RegleMetierException.class);

        assertThat(candidatures.count()).isEqualTo(candidaturesAvant);
        assertThat(historiques.count()).isEqualTo(historiquesAvant);
    }

    // T-US05-16 — CA-2
    @Test
    void appliqueLaLimiteSurLesDonneesDeDemo() {
        service.candidater(9L, LETTRE, "etu.gi2");

        assertThatThrownBy(() -> service.candidater(10L, LETTRE, "etu.gi2"))
                .isInstanceOf(RegleMetierException.class)
                .hasMessage("Vous avez déjà 5 candidatures actives (maximum).");
    }

    // T-US05-17 — EF-02
    @Test
    void neListeQueSesCandidatures() {
        List<CandidatureDeposee> miennes = service.mesCandidatures("etu.gi3");

        assertThat(miennes).extracting(CandidatureDeposee::idOffre).containsExactlyInAnyOrder(3L, 4L);
    }

    // T-US05-18 — plan §6
    @Test
    void signaleUneOffreInexistante() {
        assertThatThrownBy(() -> service.consulter(999L, "etu.gi1"))
                .isInstanceOf(OffreIntrouvableException.class);
        assertThatThrownBy(() -> service.candidater(999L, LETTRE, "etu.gi1"))
                .isInstanceOf(OffreIntrouvableException.class);
    }
}
