package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

// Sans @Transactional : on observe la vraie annulation de la transaction du service
@SpringBootTest
class CandidatureAtomiciteTest {

    @Autowired
    private ServiceCandidature service;
    @Autowired
    private CandidatureRepository candidatures;
    @MockitoSpyBean
    private HistoriqueStatutRepository historiques;

    // T-US05-19 — RG-02
    @Test
    void annuleLaCandidatureSiLHistoriqueEchoue() {
        long avant = candidatures.count();
        doThrow(new IllegalStateException("écriture impossible")).when(historiques).save(any());

        assertThatThrownBy(() -> service.candidater(9L, "Lettre fictive.", "etu.gi2"))
                .hasMessageContaining("écriture impossible");

        assertThat(candidatures.count()).isEqualTo(avant);
    }
}
