package ma.ensa.stageflow.web;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.util.Map;
import java.util.UUID;
import ma.ensa.stageflow.domaine.Role;
import ma.ensa.stageflow.domaine.Utilisateur;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Parcours « candidater » dans Chromium (installation : voir README). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CandidaterE2ETest {

    private static final String OFFRE = "Outil de gestion des tickets";
    private static final String CONFIRMATION = "Candidature envoyée.";

    private static Playwright playwright;
    private static Browser navigateur;

    @LocalServerPort
    private int port;
    @Autowired
    private UtilisateurRepository utilisateurs;
    @Autowired
    private FiliereRepository filieres;
    @Autowired
    private PasswordEncoder encodeur;

    private BrowserContext contexte;
    private Page page;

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
    void connecterUnNouvelEtudiant() {
        // Compte propre au test, avec un mot de passe aléatoire
        String identifiant = "e2e." + UUID.randomUUID();
        String motDePasse = UUID.randomUUID().toString();
        utilisateurs.save(new Utilisateur(identifiant, encodeur.encode(motDePasse), "Étudiant de bout en bout",
                Role.ETUDIANT, filieres.findById(1L).orElseThrow(), null));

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

    // T-US05-38 — CA-1, ENF-04
    @Test
    void candidateDepuisLaConnexion() {
        ouvrirLOffre();
        page.getByLabel("Lettre de motivation").fill("Lettre de motivation fictive.");
        page.getByLabel("Lettre de motivation").press("Tab");
        assertThat(bouton("Envoyer ma candidature")).isFocused();
        page.keyboard().press("Enter");

        assertThat(page.getByRole(AriaRole.STATUS)).hasText(CONFIRMATION);
        Locator ligne = page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHasText(OFFRE));
        assertThat(ligne).containsText("soumise");
    }

    // T-US05-39 — CA-2
    @Test
    void voitLeRefusDUneSecondeCandidature() {
        ouvrirLOffre();
        envoyerLaLettre();
        assertThat(page.getByRole(AriaRole.STATUS)).hasText(CONFIRMATION);

        page.navigate(url("/etudiant/accueil"));
        ouvrirLOffre();
        envoyerLaLettre();

        assertThat(page.getByRole(AriaRole.ALERT)).hasText("Vous avez déjà candidaté à cette offre.");
    }

    private String url(String chemin) {
        return "http://localhost:" + port + chemin;
    }

    private void ouvrirLOffre() {
        lien("Offres de stage").click();
        lien(OFFRE).click();
    }

    private void envoyerLaLettre() {
        page.getByLabel("Lettre de motivation").fill("Lettre de motivation fictive.");
        bouton("Envoyer ma candidature").click();
    }

    private Locator bouton(String nom) {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(nom));
    }

    private Locator lien(String nom) {
        return page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(nom));
    }
}
