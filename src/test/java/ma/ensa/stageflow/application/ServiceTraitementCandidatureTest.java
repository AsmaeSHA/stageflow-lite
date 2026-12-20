package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import ma.ensa.stageflow.domaine.HistoriqueStatut;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.RegleMetierException;
import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.domaine.TypeObjet;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ServiceTraitementCandidatureTest {

    private static final long C4_SOUMISE_RIF = 4L;
    private static final long C5_EN_ETUDE_ATLAS = 5L;
    private static final long C8_SOUMISE_ATLAS = 8L;
    private static final long C9_EN_ETUDE_RIF = 9L;
    private static final long INCONNUE = 9999L;
    private static final String ATLAS = "tuteur.atlas";
    private static final String RIF = "tuteur.rif";

    @Autowired
    private ServiceTraitementCandidature service;
    @Autowired
    private CandidatureRepository candidatures;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private HistoriqueStatutRepository historiques;

    // T-US06-08 — P1, EF-02
    @Test
    void listeLesCandidaturesDeSonEntreprise() {
        assertThat(service.lister(ATLAS)).extracting(CandidatureRecue::id).containsExactly(2L, 3L, 5L, 8L);
        assertThat(service.lister(RIF)).extracting(CandidatureRecue::id).containsExactly(1L, 4L, 6L, 7L, 9L);
    }

    // T-US06-09 — P10, RG-02
    @Test
    void consulteUneCandidatureAvecSonHistorique() {
        CandidatureRecue vue = service.consulter(C9_EN_ETUDE_RIF, RIF);

        assertThat(vue.id()).isEqualTo(C9_EN_ETUDE_RIF);
        assertThat(vue.nomCandidat()).isEqualTo("Étudiant GI 2");
        assertThat(vue.titreOffre()).isEqualTo("Supervision de capteurs");
        assertThat(vue.lettre()).isEqualTo("Lettre de motivation fictive pour ce stage.");
        assertThat(vue.statut()).isEqualTo(StatutCandidature.EN_ETUDE);
        assertThat(vue.historique()).hasSize(2);
        CandidatureRecue.EntreeHistorique creation = vue.historique().get(0);
        assertThat(creation.ancienStatut()).isNull();
        assertThat(creation.nouveauStatut()).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(creation.auteur()).isEqualTo("Étudiant GI 2");
        CandidatureRecue.EntreeHistorique etude = vue.historique().get(1);
        assertThat(etude.ancienStatut()).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(etude.nouveauStatut()).isEqualTo(StatutCandidature.EN_ETUDE);
        assertThat(etude.auteur()).isEqualTo("Tuteur Rif");
        assertThat(etude.dateHeure()).isNotNull();
    }

    // T-US06-10 — CA-1, RG-02
    @Test
    void historiseLaMiseEnEtude() {
        int avant = historiqueDe(C8_SOUMISE_ATLAS).size();
        Instant debut = Instant.now();

        service.mettreEnEtude(C8_SOUMISE_ATLAS, ATLAS);

        assertThat(statut(C8_SOUMISE_ATLAS)).isEqualTo(StatutCandidature.EN_ETUDE);
        verifierNouvelleEntree(C8_SOUMISE_ATLAS, avant, "SOUMISE", "EN_ETUDE", debut);
    }

    // T-US06-11 — CA-1, RG-02
    @Test
    void historiseLaRetenue() {
        int avant = historiqueDe(C5_EN_ETUDE_ATLAS).size();
        Instant debut = Instant.now();

        service.retenir(C5_EN_ETUDE_ATLAS, ATLAS);

        assertThat(statut(C5_EN_ETUDE_ATLAS)).isEqualTo(StatutCandidature.RETENUE);
        verifierNouvelleEntree(C5_EN_ETUDE_ATLAS, avant, "EN_ETUDE", "RETENUE", debut);
    }

    // T-US06-12 — CA-2, RG-02
    @Test
    void historiseLeRefus() {
        int avant = historiqueDe(C5_EN_ETUDE_ATLAS).size();
        Instant debut = Instant.now();

        service.refuser(C5_EN_ETUDE_ATLAS, ATLAS);

        assertThat(statut(C5_EN_ETUDE_ATLAS)).isEqualTo(StatutCandidature.REFUSEE);
        verifierNouvelleEntree(C5_EN_ETUDE_ATLAS, avant, "EN_ETUDE", "REFUSEE", debut);
    }

    // T-US06-13 — CA-1
    @Test
    void enchaineEtudePuisRetenue() {
        int avant = historiqueDe(C8_SOUMISE_ATLAS).size();

        service.mettreEnEtude(C8_SOUMISE_ATLAS, ATLAS);
        service.retenir(C8_SOUMISE_ATLAS, ATLAS);

        assertThat(statut(C8_SOUMISE_ATLAS)).isEqualTo(StatutCandidature.RETENUE);
        List<HistoriqueStatut> entrees = historiqueDe(C8_SOUMISE_ATLAS);
        assertThat(entrees).hasSize(avant + 2);
        List<HistoriqueStatut> nouvelles = entrees.stream()
                .sorted(Comparator.comparing(HistoriqueStatut::getId)).skip(avant).toList();
        assertThat(nouvelles).extracting(HistoriqueStatut::getAncienStatut)
                .containsExactly("SOUMISE", "EN_ETUDE");
        assertThat(nouvelles).extracting(HistoriqueStatut::getNouveauStatut)
                .containsExactly("EN_ETUDE", "RETENUE");
    }

    // T-US06-14 — CA-2
    @Test
    void refuseUnPassageNonPrevu() {
        long historique = historiques.count();

        assertThatThrownBy(() -> service.retenir(C8_SOUMISE_ATLAS, ATLAS))
                .isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> service.refuser(C8_SOUMISE_ATLAS, ATLAS))
                .isInstanceOf(RegleMetierException.class);

        assertThat(statut(C8_SOUMISE_ATLAS)).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(historiques.count()).isEqualTo(historique);
    }

    // T-US06-15 — CA-3, ENF-01
    @Test
    void refuseUneAutreEntreprise() {
        long historique = historiques.count();

        assertThatThrownBy(() -> service.consulter(C8_SOUMISE_ATLAS, RIF))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.mettreEnEtude(C8_SOUMISE_ATLAS, RIF))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.retenir(C8_SOUMISE_ATLAS, RIF))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.refuser(C8_SOUMISE_ATLAS, RIF))
                .isInstanceOf(AccessDeniedException.class);

        assertThat(statut(C8_SOUMISE_ATLAS)).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(historiques.count()).isEqualTo(historique);
    }

    // T-US06-16 — CA-3
    @Test
    void verifieLEntrepriseAvantLaTransition() {
        assertThatThrownBy(() -> service.retenir(C8_SOUMISE_ATLAS, RIF))
                .isInstanceOf(AccessDeniedException.class)
                .isNotInstanceOf(RegleMetierException.class);
    }

    // T-US06-17 — P9
    @Test
    void signaleUneCandidatureInconnue() {
        assertThatThrownBy(() -> service.consulter(INCONNUE, ATLAS))
                .isInstanceOf(CandidatureIntrouvableException.class);
        assertThatThrownBy(() -> service.mettreEnEtude(INCONNUE, ATLAS))
                .isInstanceOf(CandidatureIntrouvableException.class);
        assertThatThrownBy(() -> service.retenir(INCONNUE, ATLAS))
                .isInstanceOf(CandidatureIntrouvableException.class);
        assertThatThrownBy(() -> service.refuser(INCONNUE, ATLAS))
                .isInstanceOf(CandidatureIntrouvableException.class);
    }

    // T-US06-18 — Q-17
    @Test
    void traiteUneCandidatureDUneOffrePourvue() {
        // L'offre est chargée avant la candidature : on modifie l'entité gérée, pas un proxy
        Offre offre = offres.findById(4L).orElseThrow();
        ReflectionTestUtils.setField(offre, "statut", StatutOffre.POURVUE);

        service.mettreEnEtude(C4_SOUMISE_RIF, RIF);

        assertThat(statut(C4_SOUMISE_RIF)).isEqualTo(StatutCandidature.EN_ETUDE);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.POURVUE);
        assertThat(offre.getPostesAttribues()).isZero();
    }

    private StatutCandidature statut(long id) {
        return candidatures.findById(id).orElseThrow().getStatut();
    }

    private List<HistoriqueStatut> historiqueDe(long idCandidature) {
        return historiques.findAll().stream()
                .filter(h -> h.getObjetType() == TypeObjet.CANDIDATURE && h.getObjetId() == idCandidature)
                .toList();
    }

    private void verifierNouvelleEntree(long idCandidature, int avant, String ancien, String nouveau,
                                        Instant debut) {
        List<HistoriqueStatut> entrees = historiqueDe(idCandidature);
        assertThat(entrees).hasSize(avant + 1);
        HistoriqueStatut entree = entrees.stream()
                .filter(h -> nouveau.equals(h.getNouveauStatut()) && ancien.equals(h.getAncienStatut()))
                .reduce((premiere, derniere) -> derniere).orElseThrow();
        assertThat(entree.getAuteur().getIdentifiant()).isEqualTo(ATLAS);
        assertThat(entree.getDateHeure()).isBetween(debut, Instant.now());
        assertThat(entree.getMotif()).isNull();
    }
}
