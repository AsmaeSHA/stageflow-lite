package ma.ensa.stageflow.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import ma.ensa.stageflow.HorlogeFigee;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.persistance.OffreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Import(HorlogeFigee.class)
@Transactional
class DonneesDemoDateLimiteTest {

    @Autowired
    private OffreRepository offres;

    private LocalDate dateDe(long idOffre) {
        return offres.findById(idOffre).map(Offre::getDateLimiteCandidature).orElse(null);
    }

    // T-US09-24 — donnees.md (dates limites de démonstration)
    @Test
    void contientLesDatesLimitesDeDemonstration() {
        assertThat(dateDe(2L)).isEqualTo(LocalDate.of(2026, 12, 15));
        assertThat(offres.findAllById(List.of(1L, 3L, 4L, 5L, 6L, 7L, 8L)))
                .hasSize(7)
                .allSatisfy(o -> assertThat(o.getDateLimiteCandidature()).isNull());
        assertThat(dateDe(10L)).isNotNull();
        assertThat(dateDe(9L)).isEqualTo(dateDe(10L).plusDays(30));
    }
}
