package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import java.util.Map;
import ma.ensa.stageflow.domaine.Candidature;
import ma.ensa.stageflow.domaine.Filiere;
import ma.ensa.stageflow.domaine.Role;
import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.domaine.Utilisateur;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ServiceTableauDeBordTest {

    private static final long GI = 1L;
    private static final long GIND = 2L;

    private static final long ETU_GI2 = 2L;
    private static final long ETU_GIND1 = 4L;

    private static final long O1 = 1L;
    private static final long O2 = 2L;
    private static final long O6_GIND = 6L;

    private static final long C4_SOUMISE = 4L;

    @Autowired
    private ServiceTableauDeBord service;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private CandidatureRepository candidatures;
    @Autowired
    private HistoriqueStatutRepository historiques;
    @Autowired
    private FiliereRepository filieres;
    @Autowired
    private UtilisateurRepository utilisateurs;

    // T-US08-05 — CA-1, E1
    @Test
    void compteLesOffresParStatut() {
        TableauDeBord gi = service.consulter(GI, "resp.gi");
        TableauDeBord gind = service.consulter(GIND, "resp.gind");

        assertThat(gi.offresParStatut()).containsAllEntriesOf(Map.of(
                StatutOffre.BROUILLON, 1L,
                StatutOffre.SOUMISE, 1L,
                StatutOffre.PUBLIEE, 6L,
                StatutOffre.POURVUE, 1L));
        assertThat(gind.offresParStatut()).containsAllEntriesOf(Map.of(
                StatutOffre.BROUILLON, 0L,
                StatutOffre.SOUMISE, 0L,
                StatutOffre.PUBLIEE, 1L,
                StatutOffre.POURVUE, 0L));
    }

    // T-US08-06 — CA-1, E2
    @Test
    void compteLesCandidaturesDeSaFiliere() {
        TableauDeBord gi = service.consulter(GI, "resp.gi");
        TableauDeBord gind = service.consulter(GIND, "resp.gind");

        assertThat(gi.totalCandidatures()).isEqualTo(8L);
        assertThat(gi.candidaturesParStatut()).containsAllEntriesOf(Map.of(
                StatutCandidature.SOUMISE, 2L,
                StatutCandidature.EN_ETUDE, 2L,
                StatutCandidature.RETENUE, 1L,
                StatutCandidature.REFUSEE, 1L,
                StatutCandidature.ACCEPTEE, 1L,
                StatutCandidature.RETIREE, 1L));
        assertThat(gind.totalCandidatures()).isEqualTo(1L);
        assertThat(gind.candidaturesParStatut().get(StatutCandidature.SOUMISE)).isEqualTo(1L);
    }

    // T-US08-07 — CA-2
    @Test
    void calculeLeTauxDesDonneesDeDemo() {
        TableauDeBord gi = service.consulter(GI, "resp.gi");
        TableauDeBord gind = service.consulter(GIND, "resp.gind");

        assertThat(gi.nombreEtudiants()).isEqualTo(3L);
        assertThat(gi.nombreEtudiantsPlaces()).isEqualTo(1L);
        assertThat(gind.nombreEtudiants()).isEqualTo(1L);
        assertThat(gind.nombreEtudiantsPlaces()).isZero();
    }

    // T-US08-08 — CA-2 (cas limite)
    @Test
    void tauxNulPourUneFiliereSansEtudiant() {
        Filiere vide = filieres.save(new Filiere("TEST", "Filière de test"));
        utilisateurs.save(new Utilisateur("resp.test", "$2a$10$empreinte.fictive.pour.les.tests.seulement",
                "Responsable test", Role.RESPONSABLE, vide, null));

        TableauDeBord tableau = service.consulter(vide.getId(), "resp.test");

        assertThat(tableau.nombreEtudiants()).isZero();
        assertThat(tableau.nombreEtudiantsPlaces()).isZero();
        assertThat(tableau.tauxPlacement()).isZero();
    }

    // T-US08-09 — CA-2, E4
    // Deux candidatures ACCEPTEE pour un même étudiant sont un état impossible par l'application (Q-10) :
    // le test les construit en SQL, uniquement comme garde-fou du « distinct ».
    @Test
    void compteUnEtudiantUneSeuleFois() {
        assertThat(service.consulter(GI, "resp.gi").nombreEtudiantsPlaces()).isEqualTo(1L);

        insererAcceptee(100L, ETU_GI2, O1);
        insererAcceptee(101L, ETU_GI2, O2);

        assertThat(service.consulter(GI, "resp.gi").nombreEtudiantsPlaces()).isEqualTo(2L);
    }

    // T-US08-10 — CA-2, donnees.md
    @Test
    void ignoreLaFiliereDeLOffreAcceptee() {
        insererAcceptee(100L, ETU_GI2, O6_GIND);

        TableauDeBord gi = service.consulter(GI, "resp.gi");
        TableauDeBord gind = service.consulter(GIND, "resp.gind");

        assertThat(gi.nombreEtudiantsPlaces()).isEqualTo(2L);
        assertThat(gi.nombreEtudiants()).isEqualTo(3L);
        assertThat(gind.offresParStatut().get(StatutOffre.PUBLIEE)).isEqualTo(1L);
        assertThat(gind.nombreEtudiantsPlaces()).isZero();
        assertThat(gind.tauxPlacement()).isZero();
    }

    // T-US08-11 — CA-2, E4
    @Test
    void neCompteQueLesEtudiantsDeLaFiliere() {
        insererAcceptee(100L, ETU_GIND1, O1);

        TableauDeBord gi = service.consulter(GI, "resp.gi");
        TableauDeBord gind = service.consulter(GIND, "resp.gind");

        assertThat(gi.nombreEtudiantsPlaces()).isEqualTo(1L);
        assertThat(gi.tauxPlacement()).isCloseTo(1.0 / 3.0, within(1e-9));
        assertThat(gind.nombreEtudiantsPlaces()).isEqualTo(1L);
        assertThat(gind.tauxPlacement()).isEqualTo(1.0);
    }

    // T-US08-12 — CA-3, ENF-01
    @Test
    void refuseUneAutreFiliere() {
        assertThatThrownBy(() -> service.consulter(GIND, "resp.gi")).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.consulter(GI, "resp.gind")).isInstanceOf(AccessDeniedException.class);
    }

    // T-US08-13 — E7, Q-18
    @Test
    void signaleUneFiliereInexistante() {
        assertThatThrownBy(() -> service.consulter(999L, "resp.gi"))
                .isInstanceOf(FiliereIntrouvableException.class);
    }

    // T-US08-14 — CA-3, EF-02
    @Test
    void refuseUnUtilisateurNonResponsable() {
        assertThatThrownBy(() -> service.consulter(GI, "etu.gi1")).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.consulter(GI, "tuteur.atlas")).isInstanceOf(AccessDeniedException.class);
    }

    // T-US08-15 — E8, plan §7
    @Test
    void neModifieRien() {
        long historiqueAvant = historiques.count();
        List<String> offresAvant = statutsDesOffres();
        List<String> candidaturesAvant = statutsDesCandidatures();

        service.consulter(GI, "resp.gi");

        assertThat(historiques.count()).isEqualTo(historiqueAvant);
        assertThat(statutsDesOffres()).isEqualTo(offresAvant);
        assertThat(statutsDesCandidatures()).isEqualTo(candidaturesAvant);
    }

    // T-US08-16 — E8, Q-20
    @Test
    void recalculeAChaqueAppel() {
        TableauDeBord avant = service.consulter(GI, "resp.gi");
        assertThat(avant.candidaturesParStatut().get(StatutCandidature.SOUMISE)).isEqualTo(2L);

        Candidature c4 = candidatures.findById(C4_SOUMISE).orElseThrow();
        c4.mettreEnEtude();
        candidatures.saveAndFlush(c4);

        TableauDeBord apres = service.consulter(GI, "resp.gi");
        assertThat(apres.candidaturesParStatut().get(StatutCandidature.SOUMISE)).isEqualTo(1L);
        assertThat(apres.candidaturesParStatut().get(StatutCandidature.EN_ETUDE)).isEqualTo(3L);
    }

    // T-US08-17 — E9
    @Test
    void donneLaFiliereDuResponsable() {
        assertThat(service.idFiliereDe("resp.gi")).isEqualTo(GI);
        assertThat(service.idFiliereDe("resp.gind")).isEqualTo(GIND);
    }

    private void insererAcceptee(long id, long idEtudiant, long idOffre) {
        jdbc.update("insert into candidature (id, etudiant_id, offre_id, lettre_motivation, statut) "
                        + "values (?, ?, ?, 'Lettre fictive de test.', 'ACCEPTEE')",
                id, idEtudiant, idOffre);
    }

    private List<String> statutsDesOffres() {
        return offres.findAll().stream().map(o -> o.getId() + ":" + o.getStatut()).sorted().toList();
    }

    private List<String> statutsDesCandidatures() {
        return candidatures.findAll().stream().map(c -> c.getId() + ":" + c.getStatut()).sorted().toList();
    }
}
