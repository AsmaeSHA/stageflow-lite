package ma.ensa.stageflow.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ChargeurDonneesDemoTest {

    @Autowired
    private ChargeurDonneesDemo chargeur;
    @Autowired
    private UtilisateurRepository utilisateurs;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private CandidatureRepository candidatures;
    @Autowired
    private HistoriqueStatutRepository historiques;

    // T-US01-28 — plan.md §8
    @Test
    void neRechargePasUneBaseDejaRemplie() throws Exception {
        List<Long> avant = effectifs();

        chargeur.run(new DefaultApplicationArguments());

        assertThat(effectifs()).isEqualTo(avant).doesNotContain(0L);
    }

    private List<Long> effectifs() {
        return List.of(utilisateurs.count(), offres.count(), candidatures.count(), historiques.count());
    }
}
