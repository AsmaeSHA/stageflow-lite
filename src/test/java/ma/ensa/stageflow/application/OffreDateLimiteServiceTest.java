package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import ma.ensa.stageflow.HorlogeFigee;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

/** Saisie de la date limite par le tuteur (US-09). */
@SpringBootTest
@Import(HorlogeFigee.class)
@Transactional
class OffreDateLimiteServiceTest {

    private static final String ATLAS = "tuteur.atlas";
    private static final String RIF = "tuteur.rif";
    private static final LocalDate DATE = LocalDate.of(2030, 1, 31);

    @Autowired
    private OffreService service;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private FiliereRepository filieres;

    private Long idGi() {
        return filieres.findAll().stream()
                .filter(f -> f.getCode().equals("GI"))
                .findFirst().orElseThrow().getId();
    }

    private SaisieOffre saisie(LocalDate dateLimite) {
        return new SaisieOffre("Titre de test", "Description de test", idGi(), 10, "Rabat", 2, dateLimite);
    }

    private LocalDate dateEnregistree(Long idOffre) {
        return offres.findById(idOffre).orElseThrow().getDateLimiteCandidature();
    }

    // T-US09-05 — CA-1
    @Test
    void enregistreLaDateALaCreationEtALaModification() {
        OffreVue creee = service.creer(saisie(DATE), ATLAS);

        assertThat(creee.dateLimiteCandidature()).isEqualTo(DATE);
        assertThat(dateEnregistree(creee.id())).isEqualTo(DATE);

        service.modifier(creee.id(), saisie(DATE.plusDays(10)), ATLAS);

        assertThat(service.consulter(creee.id(), ATLAS).dateLimiteCandidature()).isEqualTo(DATE.plusDays(10));
        assertThat(dateEnregistree(creee.id())).isEqualTo(DATE.plusDays(10));
    }

    // T-US09-06 — CA-1 (anciennes signatures, plan.md §4)
    @Test
    void lesAnciennesSignaturesPassentUneDateVide() {
        OffreVue creee = service.creer("Titre de test", "Description de test", idGi(), 10, "Rabat", 2, ATLAS);
        assertThat(dateEnregistree(creee.id())).isNull();

        service.modifier(creee.id(), saisie(DATE), ATLAS);
        service.modifier(creee.id(), "Titre de test", "Description de test", idGi(), 10, "Rabat", 2, ATLAS);

        assertThat(dateEnregistree(creee.id())).isNull();
    }

    // T-US09-07 — CA-1, EF-02
    @Test
    void refuseLaDateDUnTuteurDUneAutreEntreprise() {
        Long id = service.creer(saisie(DATE), ATLAS).id();
        SaisieOffre autreDate = saisie(DATE.plusDays(1));

        assertThatThrownBy(() -> service.modifier(id, autreDate, RIF)).isInstanceOf(AccessDeniedException.class);
        assertThat(dateEnregistree(id)).isEqualTo(DATE);
    }
}
