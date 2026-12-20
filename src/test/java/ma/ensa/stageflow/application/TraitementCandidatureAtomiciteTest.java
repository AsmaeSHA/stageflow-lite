package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

// Sans @Transactional : on observe la vraie annulation de la transaction du service
@SpringBootTest
class TraitementCandidatureAtomiciteTest {

    private static final long C8_SOUMISE = 8L;

    @Autowired
    private ServiceTraitementCandidature service;
    @Autowired
    private CandidatureRepository candidatures;
    @MockitoSpyBean
    private HistoriqueStatutRepository historiques;

    // T-US06-19 — RG-02
    @Test
    void annuleLeChangementSiLHistoriqueEchoue() {
        doThrow(new IllegalStateException("écriture impossible")).when(historiques).save(any());

        assertThatThrownBy(() -> service.mettreEnEtude(C8_SOUMISE, "tuteur.atlas"))
                .hasMessageContaining("écriture impossible");

        assertThat(candidatures.findById(C8_SOUMISE).orElseThrow().getStatut())
                .isEqualTo(StatutCandidature.SOUMISE);
    }
}
