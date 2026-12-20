package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import ma.ensa.stageflow.domaine.Candidature;
import ma.ensa.stageflow.domaine.HistoriqueStatut;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.RegleMetierException;
import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.domaine.TypeObjet;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

/** Acceptation et retrait sur les candidatures de démonstration (identifiants C1 à C9 = 1 à 9). */
@SpringBootTest
@Transactional
class ServiceDecisionTest {

    private static final long O3 = 3L;
    private static final long O4 = 4L;
    private static final long O9 = 9L;
    private static final long C3_RETENUE = 3L;
    private static final long C4_SOUMISE = 4L;
    private static final long C6_REFUSEE = 6L;
    private static final long C8_SOUMISE = 8L;
    private static final long C9_EN_ETUDE = 9L;
    private static final long INCONNUE = 999_999L;
    private static final String GI2 = "etu.gi2";

    @Autowired
    private ServiceCandidature service;
    @Autowired
    private CandidatureRepository candidatures;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private HistoriqueStatutRepository historiques;

    private Set<Long> historiquesInitiaux;

    @BeforeEach
    void memoriserLHistorique() {
        historiquesInitiaux = historiques.findAll().stream()
                .map(HistoriqueStatut::getId)
                .collect(Collectors.toSet());
    }

    // T-US07-10 — CA-1
    @Test
    void accepteEtRetireLesAutres() {
        service.accepter(C3_RETENUE, GI2);

        assertThat(statut(C3_RETENUE)).isEqualTo(StatutCandidature.ACCEPTEE);
        assertThat(List.of(statut(C4_SOUMISE), statut(C8_SOUMISE), statut(C9_EN_ETUDE)))
                .containsOnly(StatutCandidature.RETIREE);
        assertThat(offre(O3).getPostesAttribues()).isEqualTo(1);
        assertThat(offre(O3).getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        assertThat(statut(5L)).isEqualTo(StatutCandidature.EN_ETUDE);
        assertThat(statut(7L)).isEqualTo(StatutCandidature.SOUMISE);
    }

    // T-US07-11 — CA-1, RG-02
    @Test
    void historiseChaqueChangement() {
        service.accepter(C3_RETENUE, GI2);

        assertThat(nouvellesEntrees())
                .extracting(HistoriqueStatut::getObjetType, HistoriqueStatut::getObjetId,
                        HistoriqueStatut::getAncienStatut, HistoriqueStatut::getNouveauStatut,
                        h -> h.getAuteur().getIdentifiant())
                .containsExactlyInAnyOrder(
                        tuple(TypeObjet.CANDIDATURE, C3_RETENUE, "RETENUE", "ACCEPTEE", GI2),
                        tuple(TypeObjet.CANDIDATURE, C4_SOUMISE, "SOUMISE", "RETIREE", GI2),
                        tuple(TypeObjet.CANDIDATURE, C8_SOUMISE, "SOUMISE", "RETIREE", GI2),
                        tuple(TypeObjet.CANDIDATURE, C9_EN_ETUDE, "EN_ETUDE", "RETIREE", GI2));
        assertThat(nouvellesEntrees()).allSatisfy(entree -> {
            assertThat(entree.getDateHeure()).isNotNull();
            assertThat(entree.getMotif()).isNull();
        });
    }

    // T-US07-12 — CA-2, RG-02, Q-17
    @Test
    void pourvoitEtHistoriseLOffre() {
        forcer(C4_SOUMISE, StatutCandidature.RETENUE);
        forcer(C6_REFUSEE, StatutCandidature.RETENUE);

        service.accepter(C4_SOUMISE, GI2);

        assertThat(offre(O4).getStatut()).isEqualTo(StatutOffre.POURVUE);
        assertThat(offre(O4).getPostesAttribues()).isEqualTo(1);
        assertThat(statut(C6_REFUSEE)).isEqualTo(StatutCandidature.RETENUE);
        assertThat(nouvellesEntrees())
                .filteredOn(h -> h.getObjetType() == TypeObjet.OFFRE)
                .extracting(HistoriqueStatut::getObjetId, HistoriqueStatut::getAncienStatut,
                        HistoriqueStatut::getNouveauStatut, h -> h.getAuteur().getIdentifiant())
                .containsExactly(tuple(O4, "PUBLIEE", "POURVUE", GI2));
    }

    // T-US07-13 — CA-3
    @Test
    void nEcritRienSansPoste() {
        Offre offre = offre(O3);
        ReflectionTestUtils.setField(offre, "postesAttribues", 2);
        ReflectionTestUtils.setField(offre, "statut", StatutOffre.POURVUE);

        assertThatThrownBy(() -> service.accepter(C3_RETENUE, GI2))
                .isInstanceOf(RegleMetierException.class)
                .hasMessage("Cette offre n'a plus de poste disponible.");

        assertThat(statut(C3_RETENUE)).isEqualTo(StatutCandidature.RETENUE);
        assertThat(statut(C4_SOUMISE)).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(offre(O3).getPostesAttribues()).isEqualTo(2);
        assertThat(nouvellesEntrees()).isEmpty();
    }

    // T-US07-14 — CA-4, RG-02
    @Test
    void retireEtHistorise() {
        service.retirer(C4_SOUMISE, GI2);
        service.retirer(C9_EN_ETUDE, GI2);

        assertThat(statut(C4_SOUMISE)).isEqualTo(StatutCandidature.RETIREE);
        assertThat(statut(C9_EN_ETUDE)).isEqualTo(StatutCandidature.RETIREE);
        assertThat(nouvellesEntrees())
                .extracting(HistoriqueStatut::getObjetId, HistoriqueStatut::getAncienStatut,
                        HistoriqueStatut::getNouveauStatut, h -> h.getAuteur().getIdentifiant())
                .containsExactlyInAnyOrder(
                        tuple(C4_SOUMISE, "SOUMISE", "RETIREE", GI2),
                        tuple(C9_EN_ETUDE, "EN_ETUDE", "RETIREE", GI2));
    }

    // T-US07-15 — CA-4
    @Test
    void refuseDeRetirerUneRetenue() {
        assertThatThrownBy(() -> service.retirer(C3_RETENUE, GI2))
                .isInstanceOf(RegleMetierException.class)
                .hasMessage("Cette candidature ne peut pas être retirée.");

        assertThat(statut(C3_RETENUE)).isEqualTo(StatutCandidature.RETENUE);
        assertThat(nouvellesEntrees()).isEmpty();
    }

    // T-US07-16 — invariants, EF-06
    @Test
    void interditDeRecandidaterApresAcceptationOuRetrait() {
        service.retirer(C4_SOUMISE, GI2);
        assertThatThrownBy(() -> service.candidater(O4, "Lettre fictive.", GI2))
                .hasMessage("Vous avez déjà candidaté à cette offre.");

        service.accepter(C3_RETENUE, GI2);
        assertThatThrownBy(() -> service.candidater(O9, "Lettre fictive.", GI2))
                .hasMessage("Vous avez déjà accepté un stage : vous ne pouvez plus candidater.");
    }

    // T-US07-17 — CA-5
    @Test
    void refuseLaCandidatureDAutrui() {
        assertThatThrownBy(() -> service.consulterCandidature(C3_RETENUE, "etu.gi3"))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.accepter(C3_RETENUE, "etu.gi3"))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.retirer(C4_SOUMISE, "etu.gi3"))
                .isInstanceOf(AccessDeniedException.class);

        assertThat(statut(C3_RETENUE)).isEqualTo(StatutCandidature.RETENUE);
        assertThat(statut(C4_SOUMISE)).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(nouvellesEntrees()).isEmpty();
    }

    // T-US07-18 — plan.md §4
    @Test
    void signaleUneCandidatureInexistante() {
        assertThatThrownBy(() -> service.consulterCandidature(INCONNUE, GI2))
                .isInstanceOf(CandidatureIntrouvableException.class);
        assertThatThrownBy(() -> service.accepter(INCONNUE, GI2))
                .isInstanceOf(CandidatureIntrouvableException.class);
        assertThatThrownBy(() -> service.retirer(INCONNUE, GI2))
                .isInstanceOf(CandidatureIntrouvableException.class);
    }

    private Candidature candidature(long id) {
        return candidatures.findById(id).orElseThrow();
    }

    private StatutCandidature statut(long idCandidature) {
        return candidature(idCandidature).getStatut();
    }

    private Offre offre(long id) {
        return offres.findById(id).orElseThrow();
    }

    /** US-06 n'existe pas encore : le statut est imposé directement. */
    private void forcer(long idCandidature, StatutCandidature statut) {
        ReflectionTestUtils.setField(candidature(idCandidature), "statut", statut);
    }

    private List<HistoriqueStatut> nouvellesEntrees() {
        return historiques.findAll().stream()
                .filter(h -> !historiquesInitiaux.contains(h.getId()))
                .toList();
    }
}
