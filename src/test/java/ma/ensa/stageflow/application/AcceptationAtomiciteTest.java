package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mockingDetails;

import java.util.concurrent.atomic.AtomicInteger;
import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import org.junit.jupiter.api.Test;
import org.mockito.stubbing.Answer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

// Sans @Transactional : on observe la vraie annulation de la transaction du service
@SpringBootTest
@DirtiesContext
class AcceptationAtomiciteTest {

    @Autowired
    private ServiceCandidature service;
    @Autowired
    private CandidatureRepository candidatures;
    @Autowired
    private OffreRepository offres;
    @MockitoSpyBean
    private HistoriqueStatutRepository historiques;

    // T-US07-19 — CA-1, RG-02
    @Test
    void annuleToutSiLHistoriqueEchoue() {
        long avant = historiques.count();
        Answer<?> reel = mockingDetails(historiques).getMockCreationSettings().getDefaultAnswer();
        AtomicInteger appels = new AtomicInteger();
        // L'acceptation de C3 écrit 4 entrées : les 3 premières réussissent, la dernière échoue
        doAnswer(appel -> {
            if (appels.incrementAndGet() == 4) {
                throw new IllegalStateException("écriture impossible");
            }
            return reel.answer(appel);
        }).when(historiques).save(any());

        assertThatThrownBy(() -> service.accepter(3L, "etu.gi2"))
                .hasMessageContaining("écriture impossible");

        assertThat(appels).hasValue(4);
        assertThat(statut(3L)).isEqualTo(StatutCandidature.RETENUE);
        assertThat(statut(4L)).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(statut(8L)).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(statut(9L)).isEqualTo(StatutCandidature.EN_ETUDE);
        assertThat(offres.findById(3L).orElseThrow().getPostesAttribues()).isZero();
        assertThat(historiques.count()).isEqualTo(avant);
    }

    private StatutCandidature statut(long id) {
        return candidatures.findById(id).orElseThrow().getStatut();
    }
}
