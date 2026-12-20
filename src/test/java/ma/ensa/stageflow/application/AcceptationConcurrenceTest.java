package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import ma.ensa.stageflow.domaine.Candidature;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.RegleMetierException;
import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.util.ReflectionTestUtils;

// Sans @Transactional : les deux acceptations doivent être réellement validées en base
@SpringBootTest
@DirtiesContext
class AcceptationConcurrenceTest {

    private static final long O4_UN_POSTE = 4L;
    private static final long C4_ETU_GI2 = 4L;
    private static final long C6_ETU_GI3 = 6L;

    @Autowired
    private ServiceCandidature service;
    @Autowired
    private CandidatureRepository candidatures;
    @Autowired
    private OffreRepository offres;

    // T-US07-20 — CA-3, Q-19
    @Test
    void nAttribuePasDeuxFoisLeDernierPoste() throws Exception {
        retenir(C4_ETU_GI2);
        retenir(C6_ETU_GI3);
        CountDownLatch depart = new CountDownLatch(1);
        ExecutorService executeur = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> premier = executeur.submit(acceptation(C4_ETU_GI2, "etu.gi2", depart));
            Future<Boolean> second = executeur.submit(acceptation(C6_ETU_GI3, "etu.gi3", depart));
            depart.countDown();

            assertThat(List.of(premier.get(30, TimeUnit.SECONDS), second.get(30, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(true, false);
        } finally {
            executeur.shutdownNow();
        }
        Offre offre = offres.findById(O4_UN_POSTE).orElseThrow();
        assertThat(offre.getPostesAttribues()).isEqualTo(1);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.POURVUE);
        assertThat(candidatures.findAllById(List.of(C4_ETU_GI2, C6_ETU_GI3)))
                .extracting(Candidature::getStatut)
                .containsExactlyInAnyOrder(StatutCandidature.ACCEPTEE, StatutCandidature.RETENUE);
    }

    private void retenir(long idCandidature) {
        Candidature candidature = candidatures.findById(idCandidature).orElseThrow();
        ReflectionTestUtils.setField(candidature, "statut", StatutCandidature.RETENUE);
        candidatures.save(candidature);
    }

    /** Vrai si l'acceptation est validée, faux si la règle métier ou le verrou la refuse. */
    private Callable<Boolean> acceptation(long idCandidature, String identifiant, CountDownLatch depart) {
        return () -> {
            depart.await();
            try {
                service.accepter(idCandidature, identifiant);
                return true;
            } catch (RegleMetierException | OptimisticLockingFailureException e) {
                return false;
            }
        };
    }
}
