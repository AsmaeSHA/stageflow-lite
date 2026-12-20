package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import ma.ensa.stageflow.domaine.RegleMetierException;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

// Sans @Transactional : les deux envois doivent être réellement validés en base
@SpringBootTest
@DirtiesContext
class CandidatureConcurrenceTest {

    private static final long ID_ETU_GI2 = 2L;

    @Autowired
    private ServiceCandidature service;
    @Autowired
    private CandidatureRepository candidatures;

    // T-US05-20 — CA-2, invariant des 5 candidatures actives
    @Test
    void neDepassePasCinqAvecDeuxEnvoisSimultanes() throws Exception {
        CountDownLatch depart = new CountDownLatch(1);
        ExecutorService executeur = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> premier = executeur.submit(envoi(9L, depart));
            Future<Boolean> second = executeur.submit(envoi(10L, depart));
            depart.countDown();

            assertThat(List.of(premier.get(30, TimeUnit.SECONDS), second.get(30, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(true, false);
        } finally {
            executeur.shutdownNow();
        }
        assertThat(candidatures.findAll())
                .filteredOn(c -> c.getEtudiant().getId() == ID_ETU_GI2 && c.getStatut().estActive())
                .hasSize(5);
    }

    /** Vrai si la candidature est enregistrée, faux si une règle métier la refuse. */
    private Callable<Boolean> envoi(long idOffre, CountDownLatch depart) {
        return () -> {
            depart.await();
            try {
                service.candidater(idOffre, "Lettre fictive.", "etu.gi2");
                return true;
            } catch (RegleMetierException e) {
                return false;
            }
        };
    }
}
