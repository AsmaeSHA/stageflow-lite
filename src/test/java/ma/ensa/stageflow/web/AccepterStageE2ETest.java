package ma.ensa.stageflow.web;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import ma.ensa.stageflow.domaine.Candidature;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.Role;
import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.domaine.Utilisateur;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.EntrepriseRepository;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

/** Parcours « accepter un stage » dans Chromium (installation : voir README). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AccepterStageE2ETest {

    private static final int TABULATIONS_MAX = 15;

    private static Playwright playwright;
    private static Browser navigateur;

    @LocalServerPort
    private int port;
    @Autowired
    private UtilisateurRepository utilisateurs;
    @Autowired
    private FiliereRepository filieres;
    @Autowired
    private EntrepriseRepository entreprises;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private CandidatureRepository candidatures;
    @Autowired
    private PasswordEncoder encodeur;

    private BrowserContext contexte;
    private Page page;
    private Offre offreRetenue;
    private Offre autreOffre;

    @BeforeAll
    static void ouvrirLeNavigateur() {
        // Aucun téléchargement pendant les tests : Chromium est installé une fois par poste
        playwright = Playwright.create(new Playwright.CreateOptions()
                .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")));
        navigateur = playwright.chromium().launch();
    }

    @AfterAll
    static void fermerLeNavigateur() {
        playwright.close();
    }

    @BeforeEach
    void preparerUnEtudiantRetenu() {
        // Compte et offres propres au test, avec un mot de passe aléatoire
        String identifiant = "e2e." + UUID.randomUUID();
        String motDePasse = UUID.randomUUID().toString();
        Utilisateur etudiant = utilisateurs.save(new Utilisateur(identifiant, encodeur.encode(motDePasse),
                "Étudiant de bout en bout", Role.ETUDIANT, filieres.findById(1L).orElseThrow(), null));
        offreRetenue = publierUneOffre("Stage retenu " + UUID.randomUUID());
        autreOffre = publierUneOffre("Autre stage " + UUID.randomUUID());
        candidater(etudiant, offreRetenue, StatutCandidature.RETENUE);
        candidater(etudiant, autreOffre, StatutCandidature.SOUMISE);

        contexte = navigateur.newContext();
        page = contexte.newPage();
        page.navigate(url("/connexion"));
        page.getByLabel("Identifiant").fill(identifiant);
        page.getByLabel("Mot de passe").fill(motDePasse);
        bouton("Se connecter").click();
    }

    @AfterEach
    void fermerLaSession() {
        contexte.close();
    }

    // T-US07-35 — CA-1, CA-2, ENF-04
    @Test
    void accepteUnStageDepuisLaConnexion() {
        ouvrirLaCandidatureRetenue();
        atteindreAuClavier(bouton("Accepter"));
        page.keyboard().press("Enter");

        assertThat(page.getByRole(AriaRole.STATUS)).hasText("Candidature acceptée.");
        assertThat(ligne(offreRetenue)).containsText("acceptée");
        assertThat(ligne(autreOffre)).containsText("retirée");
        Assertions.assertThat(offres.findById(offreRetenue.getId()).orElseThrow().getStatut())
                .isEqualTo(StatutOffre.POURVUE);
    }

    // T-US07-36 — CA-3
    @Test
    void voitLeRefusQuandLOffreEstComplete() {
        ouvrirLaCandidatureRetenue();
        // Le seul poste est pris pendant que la page est ouverte
        Offre offre = offres.findById(offreRetenue.getId()).orElseThrow();
        ReflectionTestUtils.setField(offre, "postesAttribues", 1);
        ReflectionTestUtils.setField(offre, "statut", StatutOffre.POURVUE);
        offres.save(offre);

        bouton("Accepter").click();

        assertThat(page.getByRole(AriaRole.ALERT)).hasText("Cette offre n'a plus de poste disponible.");
        assertThat(page.getByRole(AriaRole.MAIN)).containsText("retenue");
    }

    private Offre publierUneOffre(String titre) {
        Offre offre = Offre.creer(titre, "Description fictive.", filieres.findById(1L).orElseThrow(), 8,
                "Rabat", 1, entreprises.findById(1L).orElseThrow());
        offre.soumettre();
        offre.publier();
        return offres.save(offre);
    }

    /** US-06 n'existe pas encore : le statut est imposé directement. */
    private void candidater(Utilisateur etudiant, Offre offre, StatutCandidature statut) {
        Candidature candidature = Candidature.soumettre(etudiant, offre, "Lettre fictive.", List.of());
        ReflectionTestUtils.setField(candidature, "statut", statut);
        candidatures.save(candidature);
    }

    private String url(String chemin) {
        return "http://localhost:" + port + chemin;
    }

    private void ouvrirLaCandidatureRetenue() {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Mes candidatures")).click();
        ligne(offreRetenue)
                .getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName("Consulter"))
                .click();
    }

    private void atteindreAuClavier(Locator cible) {
        assertThat(cible).isVisible();
        for (int i = 0; i < TABULATIONS_MAX && !estActif(cible); i++) {
            page.keyboard().press("Tab");
        }
        assertThat(cible).isFocused();
    }

    private static boolean estActif(Locator cible) {
        return (Boolean) cible.evaluate("element => element === document.activeElement");
    }

    private Locator ligne(Offre offre) {
        return page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHasText(offre.getTitre()));
    }

    private Locator bouton(String nom) {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(nom));
    }
}
