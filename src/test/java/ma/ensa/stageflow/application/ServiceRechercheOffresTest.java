package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import ma.ensa.stageflow.domaine.Entreprise;
import ma.ensa.stageflow.domaine.Filiere;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

/** Recherche des offres publiées de sa filière par mot-clé et par lieu (US-04, EF-05). */
@SpringBootTest
@Transactional
class ServiceRechercheOffresTest {

    private static final String GI1 = "etu.gi1";
    private static final String GIND1 = "etu.gind1";
    private static final List<Long> TOUTES_LES_OFFRES_GI = List.of(3L, 4L, 7L, 8L, 9L, 10L);

    @Autowired
    private ServiceCandidature service;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private FiliereRepository filieres;
    @Autowired
    private CandidatureRepository candidatures;
    @Autowired
    private HistoriqueStatutRepository historiques;

    private List<Long> ids(String identifiant, String motCle, String lieu) {
        return service.listerOffres(identifiant, motCle, lieu).stream().map(OffreOuverte::id).toList();
    }

    /** Offre GI publiée, créée par le test dans sa transaction. */
    private Long creerOffrePubliee(String titre, String lieu) {
        Filiere gi = filieres.findAll().stream()
                .filter(f -> f.getCode().equals("GI"))
                .findFirst().orElseThrow();
        Entreprise entreprise = offres.findById(3L).orElseThrow().getEntreprise();
        Offre offre = Offre.creer(titre, "Description de test", gi, 8, lieu, 1, entreprise);
        offre.soumettre();
        offre.publier();
        return offres.saveAndFlush(offre).getId();
    }

    // T-US04-01 — CA-1, CA-2
    @Test
    void listeSansCritereLesOffresPublieesDeLaFiliere() {
        assertThat(ids(GI1, null, null)).containsExactlyElementsOf(TOUTES_LES_OFFRES_GI);
        assertThat(ids(GIND1, null, null)).containsExactly(6L);
    }

    // T-US04-02 — CA-1 (signature conservée, plan.md §4)
    @Test
    void lAncienneSignatureDelegueSansCritere() {
        assertThat(service.listerOffres(GI1)).isEqualTo(service.listerOffres(GI1, null, null));
        assertThat(service.listerOffres(GIND1)).isEqualTo(service.listerOffres(GIND1, null, null));
    }

    // T-US04-03 — CA-1
    @Test
    void lesCriteresNeRevelentNiNonPublieesNiAutreFiliere() {
        assertThat(ids(GI1, "Refonte", null)).isEmpty();
        assertThat(ids(GI1, "Application mobile", null)).isEmpty();
        assertThat(ids(GI1, "Automatisation", null)).isEmpty();
        assertThat(ids(GI1, "Optimisation", null)).isEmpty();
    }

    // T-US04-04 — CA-2
    @Test
    void chercheLeMotCleDansLeTitre() {
        assertThat(ids(GI1, "stock", null)).containsExactly(3L);
    }

    // T-US04-05 — CA-2
    @Test
    void chercheLeMotCleDansLaDescription() {
        assertThat(ids(GI1, "demandes", null)).containsExactly(9L);
        assertThat(ids(GI1, "indicateurs", null)).containsExactly(4L, 10L);
    }

    // T-US04-06 — CA-2 (casse ignorée)
    @Test
    void ignoreLaCasseDuMotCle() {
        assertThat(ids(GI1, "STOCK", null)).containsExactly(3L);
        assertThat(ids(GI1, "stock", null)).containsExactly(3L);
    }

    // T-US04-07 — CA-2
    @Test
    void chercheLeLieuParContenuSansCasse() {
        assertThat(ids(GI1, null, "tanger")).containsExactly(4L, 8L);
        assertThat(ids(GI1, null, "CASA")).containsExactly(3L, 9L);
    }

    // T-US04-08 — CA-2
    @Test
    void combineMotCleEtLieu() {
        assertThat(ids(GI1, "tableau", null)).containsExactly(4L, 10L);
        assertThat(ids(GI1, "tableau", "Kénitra")).containsExactly(10L);
        assertThat(ids(GI1, "tableau", "Rabat")).isEmpty();
    }

    // T-US04-09 — CA-2
    @Test
    void renvoieUneListeVideSansCorrespondance() {
        assertThat(ids(GI1, "zzz", null)).isEmpty();
        assertThat(ids(GI1, null, "zzz")).isEmpty();
    }

    // T-US04-10 — CA-2
    @Test
    void ignoreLesCriteresBlancsEtRogneLesEspaces() {
        assertThat(ids(GI1, "", null)).containsExactlyElementsOf(TOUTES_LES_OFFRES_GI);
        assertThat(ids(GI1, "   ", "   ")).containsExactlyElementsOf(TOUTES_LES_OFFRES_GI);
        assertThat(ids(GI1, null, "")).containsExactlyElementsOf(TOUTES_LES_OFFRES_GI);
        assertThat(ids(GI1, "  stock  ", null)).containsExactly(3L);
    }

    // T-US04-11 — CA-2 (accents non ignorés, interprétation validée)
    @Test
    void neIgnorePasLesAccents() {
        assertThat(ids(GI1, null, "kenitra")).isEmpty();
        assertThat(ids(GI1, null, "Kénitra")).containsExactly(10L);
    }

    // T-US04-12 — CA-2 (chaîne contiguë, interprétation validée)
    @Test
    void traiteLeMotCleCommeUneChaineContigue() {
        assertThat(ids(GI1, "gestion de stock", null)).containsExactly(3L);
        assertThat(ids(GI1, "stock gestion", null)).isEmpty();
    }

    // T-US04-13 — CA-2 (troncature à 150, interprétation validée)
    @Test
    void tronqueLeMotCleACentCinquante() {
        Long id = creerOffrePubliee("a".repeat(150), "Rabat");

        assertThat(ids(GI1, "a".repeat(150) + "b".repeat(50), null)).containsExactly(id);
    }

    // T-US04-14 — CA-2 (troncature à 100, interprétation validée)
    @Test
    void tronqueLeLieuACent() {
        Long id = creerOffrePubliee("Offre de troncature", "l".repeat(100));

        assertThat(ids(GI1, null, "l".repeat(100) + "m".repeat(50))).containsExactly(id);
    }

    // T-US04-15 — CA-2 (caractères spéciaux cherchés littéralement)
    @Test
    void chercheLitteralementPourcentSousLigneEtAntislash() {
        Long id = creerOffrePubliee("Remise 100% bio", "Rabat");

        assertThat(ids(GI1, "%", null)).containsExactly(id);
        assertThat(ids(GI1, "_", null)).isEmpty();
        assertThat(ids(GI1, "\\", null)).isEmpty();
        assertThat(ids(GI1, null, "%")).isEmpty();
        assertThat(ids(GI1, null, "_")).isEmpty();
    }

    // T-US04-16 — CA-2, ENF-01
    @Test
    void neSeLaisseNiInjecterNiPlanter() {
        assertThat(ids(GI1, "' OR '1'='1", null)).isEmpty();
        assertThat(ids(GI1, null, "' OR '1'='1")).isEmpty();
    }

    // T-US04-17 — CA-1, EF-02
    @Test
    void nIsolePasQueLaFiliereDeLEtudiant() {
        assertThat(ids(GI1, null, "Kénitra")).containsExactly(10L);
        assertThat(ids(GIND1, null, "Kénitra")).containsExactly(6L);
    }

    // T-US04-18 — plan.md §7 (aucune écriture)
    @Test
    void neRienEcrireEnRecherche() {
        long candidaturesAvant = candidatures.count();
        long historiquesAvant = historiques.count();

        ids(GI1, "stock", null);
        ids(GI1, null, "Tanger");
        ids(GI1, "tableau", "Kénitra");
        ids(GIND1, null, null);

        assertThat(candidatures.count()).isEqualTo(candidaturesAvant);
        assertThat(historiques.count()).isEqualTo(historiquesAvant);
    }

    // T-US04-19 — EF-02
    @Test
    void refuseUnCompteInconnu() {
        assertThatThrownBy(() -> service.listerOffres("inconnu", "stock", "Rabat"))
                .isInstanceOf(AccessDeniedException.class);
    }
}
