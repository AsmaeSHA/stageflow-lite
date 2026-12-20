package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.List;
import ma.ensa.stageflow.domaine.Filiere;
import ma.ensa.stageflow.domaine.HistoriqueStatut;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.RegleMetierException;
import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.domaine.TypeObjet;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class OffreServiceTest {

    private static final long O1_BROUILLON_ATLAS = 1L;
    private static final long O2_SOUMISE_ATLAS = 2L;
    private static final long O3_PUBLIEE_ATLAS = 3L;
    private static final long INEXISTANTE = 999_999L;
    private static final String ATLAS = "tuteur.atlas";
    private static final String RIF = "tuteur.rif";

    @Autowired
    private OffreService service;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private HistoriqueStatutRepository historiques;
    @Autowired
    private FiliereRepository filieres;
    @Autowired
    private UtilisateurRepository utilisateurs;

    private Long idFiliere(String code) {
        return filieres.findAll().stream()
                .filter(f -> f.getCode().equals(code))
                .map(Filiere::getId)
                .findFirst().orElseThrow();
    }

    private OffreVue creerBrouillon() {
        return service.creer("Titre de test", "Description de test", idFiliere("GI"), 10, "Rabat", 2, ATLAS);
    }

    private List<HistoriqueStatut> historiqueDe(long idOffre) {
        return historiques.findAll().stream()
                .filter(h -> h.getObjetType() == TypeObjet.OFFRE && h.getObjetId() == idOffre)
                .sorted((a, b) -> a.getDateHeure().compareTo(b.getDateHeure()))
                .toList();
    }

    // T-US02-08 — CA-1, EF-02
    @Test
    void creeUnBrouillonPourLEntrepriseDuTuteur() {
        OffreVue vue = creerBrouillon();

        Offre offre = offres.findById(vue.id()).orElseThrow();
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(offre.getEntreprise().getNom()).isEqualTo("Atlas Logiciel");
        assertThat(offre.getPostesAttribues()).isZero();
        assertThat(offre.getFiliereCiblee().getCode()).isEqualTo("GI");
        assertThat(vue.statut()).isEqualTo(StatutOffre.BROUILLON);
    }

    // T-US02-09 — CA-1, RG-02, Q-14
    @Test
    void historiseLaCreation() {
        OffreVue vue = creerBrouillon();

        List<HistoriqueStatut> entrees = historiqueDe(vue.id());
        assertThat(entrees).hasSize(1);
        HistoriqueStatut creation = entrees.getFirst();
        assertThat(creation.getAncienStatut()).isNull();
        assertThat(creation.getNouveauStatut()).isEqualTo("BROUILLON");
        assertThat(creation.getAuteur().getIdentifiant()).isEqualTo(ATLAS);
        assertThat(creation.getDateHeure()).isNotNull();
        assertThat(creation.getMotif()).isNull();
    }

    // T-US02-10 — CA-1, RG-02
    @Test
    void modifieUnBrouillonSansNouvelleEntree() {
        long avant = historiques.count();

        service.modifier(O1_BROUILLON_ATLAS, "Titre modifié", "Description modifiée", idFiliere("GIND"), 6,
                "Tanger", 4, ATLAS);

        OffreVue vue = service.consulter(O1_BROUILLON_ATLAS, ATLAS);
        assertThat(vue.titre()).isEqualTo("Titre modifié");
        assertThat(vue.description()).isEqualTo("Description modifiée");
        assertThat(vue.filiere()).isEqualTo("Génie industriel");
        assertThat(vue.dureeSemaines()).isEqualTo(6);
        assertThat(vue.lieu()).isEqualTo("Tanger");
        assertThat(vue.nombrePostes()).isEqualTo(4);
        assertThat(vue.statut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(historiques.count()).isEqualTo(avant);
    }

    // T-US02-11 — CA-2, RG-02
    @Test
    void soumetEtHistorise() {
        OffreVue vue = creerBrouillon();

        service.soumettre(vue.id(), ATLAS);

        assertThat(offres.findById(vue.id()).orElseThrow().getStatut()).isEqualTo(StatutOffre.SOUMISE);
        List<HistoriqueStatut> entrees = historiqueDe(vue.id());
        assertThat(entrees).hasSize(2);
        HistoriqueStatut soumission = entrees.get(1);
        assertThat(soumission.getAncienStatut()).isEqualTo("BROUILLON");
        assertThat(soumission.getNouveauStatut()).isEqualTo("SOUMISE");
        assertThat(soumission.getAuteur().getIdentifiant()).isEqualTo(ATLAS);
        assertThat(soumission.getDateHeure()).isAfterOrEqualTo(entrees.getFirst().getDateHeure());
        assertThat(soumission.getMotif()).isNull();
    }

    // T-US02-12 — CA-3, RG-01, RG-02
    @ParameterizedTest
    @ValueSource(longs = {O2_SOUMISE_ATLAS, O3_PUBLIEE_ATLAS})
    void refuseLaSoumissionDUneOffreNonBrouillon(long idOffre) {
        StatutOffre statut = offres.findById(idOffre).orElseThrow().getStatut();
        long avant = historiques.count();

        assertThrows(RegleMetierException.class, () -> service.soumettre(idOffre, ATLAS));

        assertThat(offres.findById(idOffre).orElseThrow().getStatut()).isEqualTo(statut);
        assertThat(historiques.count()).isEqualTo(avant);
    }

    // T-US02-13 — CA-3, RG-01
    @ParameterizedTest
    @ValueSource(longs = {O2_SOUMISE_ATLAS, O3_PUBLIEE_ATLAS})
    void refuseLaModificationDUneOffreNonBrouillon(long idOffre) {
        String titre = offres.findById(idOffre).orElseThrow().getTitre();
        Long gi = idFiliere("GI");

        assertThrows(RegleMetierException.class,
                () -> service.modifier(idOffre, "Autre titre", "Autre", gi, 5, "Fès", 1, ATLAS));

        assertThat(offres.findById(idOffre).orElseThrow().getTitre()).isEqualTo(titre);
    }

    // T-US02-14 — CA-3, EF-02
    @ParameterizedTest
    @ValueSource(strings = {"consulter", "modifier", "soumettre"})
    void refuseLAccesAUneOffreDUneAutreEntreprise(String action) {
        String titre = offres.findById(O1_BROUILLON_ATLAS).orElseThrow().getTitre();
        long avant = historiques.count();
        Long gi = idFiliere("GI");

        assertThrows(AccessDeniedException.class, () -> {
            switch (action) {
                case "consulter" -> service.consulter(O1_BROUILLON_ATLAS, RIF);
                case "modifier" -> service.modifier(O1_BROUILLON_ATLAS, "Pirate", "Pirate", gi, 1, "Ailleurs", 1, RIF);
                default -> service.soumettre(O1_BROUILLON_ATLAS, RIF);
            }
        });

        Offre offre = offres.findById(O1_BROUILLON_ATLAS).orElseThrow();
        assertThat(offre.getTitre()).isEqualTo(titre);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(historiques.count()).isEqualTo(avant);
    }

    // T-US02-15 — plan.md (offre inexistante)
    @ParameterizedTest
    @ValueSource(strings = {"consulter", "modifier", "soumettre"})
    void signaleUneOffreIntrouvable(String action) {
        Long gi = idFiliere("GI");

        assertThrows(OffreIntrouvableException.class, () -> {
            switch (action) {
                case "consulter" -> service.consulter(INEXISTANTE, ATLAS);
                case "modifier" -> service.modifier(INEXISTANTE, "Titre", "Description", gi, 1, "Rabat", 1, ATLAS);
                default -> service.soumettre(INEXISTANTE, ATLAS);
            }
        });
    }

    // T-US02-16 — EF-02
    @Test
    void listeSeulementLesOffresDeSonEntreprise() {
        assertThat(service.lister(ATLAS)).extracting(OffreVue::id)
                .containsExactlyInAnyOrder(1L, 2L, 3L, 7L, 9L);
        assertThat(service.lister(RIF)).extracting(OffreVue::id)
                .doesNotContain(1L, 2L, 3L, 7L, 9L)
                .isNotEmpty();
    }

    // T-US02-17 — Q-13
    @Test
    void exposeLeDernierMotifDeRefus() {
        assertThat(service.consulter(O1_BROUILLON_ATLAS, ATLAS).dernierMotif()).isNotBlank();
        assertThat(service.consulter(O2_SOUMISE_ATLAS, ATLAS).dernierMotif()).isNull();

        historiques.save(new HistoriqueStatut(TypeObjet.OFFRE, O1_BROUILLON_ATLAS, "SOUMISE", "BROUILLON",
                utilisateurs.findByIdentifiant("resp.gi").orElseThrow(), Instant.now().plusSeconds(3600),
                "Second motif plus récent"));

        assertThat(service.consulter(O1_BROUILLON_ATLAS, ATLAS).dernierMotif())
                .isEqualTo("Second motif plus récent");
    }

    // T-US02-18 — CA-1
    @Test
    void proposeLesFilieres() {
        assertThat(service.filieresDisponibles()).extracting(FiliereVue::code)
                .containsExactlyInAnyOrder("GI", "GIND");
    }

    // T-US02-19 — CA-1, donnees.md
    @Test
    void refuseUneFiliereInexistante() {
        long avant = offres.count();

        assertThrows(RegleMetierException.class,
                () -> service.creer("Titre", "Description", INEXISTANTE, 10, "Rabat", 1, ATLAS));

        assertThat(offres.count()).isEqualTo(avant);
    }
}
