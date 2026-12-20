package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

// Sans @Transactional : on observe la vraie annulation de la transaction du service
@SpringBootTest
class ValidationOffreAtomiciteTest {

    @Autowired
    private ServiceValidationOffre service;
    @Autowired
    private OffreRepository offres;
    @MockitoSpyBean
    private HistoriqueStatutRepository historiques;

    // T-US03-10 — RG-02
    @Test
    void annuleLeChangementSiLHistoriqueEchoue() {
        doThrow(new IllegalStateException("écriture impossible")).when(historiques).save(any());

        assertThatThrownBy(() -> service.publier(2L, "resp.gi"))
                .hasMessageContaining("écriture impossible");

        assertThat(offres.findById(2L).orElseThrow().getStatut()).isEqualTo(StatutOffre.SOUMISE);
    }
}
