package fr.stageflow.e2e;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Parcours de bout en bout par HTTP réel (serveur démarré sur un port aléatoire, données de démonstration,
 * sessions et jetons CSRF) : publication d'une offre, candidature, traitement, acceptation, tableau de bord.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "stageflow.demo-data=true")
class ParcoursCompletE2ETest {
    private static final String MDP_DEMO = "StageFlow2026!";

    @LocalServerPort int port;

    /** Navigateur minimal : cookies de session conservés, redirections suivies. */
    private class Navigateur {
        final HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager())
                .followRedirects(HttpClient.Redirect.NORMAL).build();

        HttpResponse<String> get(String chemin) throws Exception {
            return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + chemin)).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
        }

        /** Récupère la page (pour son jeton CSRF) puis soumet le formulaire. */
        HttpResponse<String> poster(String pageFormulaire, String action, Map<String, String> champs)
                throws Exception {
            String html = get(pageFormulaire).body();
            Matcher m = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"").matcher(html);
            assertThat(m.find()).as("jeton CSRF présent sur " + pageFormulaire).isTrue();
            Map<String, String> corps = new LinkedHashMap<>(champs);
            corps.put("_csrf", m.group(1));
            String encoded = corps.entrySet().stream()
                    .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "="
                            + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                    .collect(Collectors.joining("&"));
            return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + action))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .header("Referer", "http://localhost:" + port + pageFormulaire)
                    .POST(HttpRequest.BodyPublishers.ofString(encoded)).build(), HttpResponse.BodyHandlers.ofString());
        }

        void connecter(String identifiant, String mdp) throws Exception {
            poster("/connexion", "/connexion", Map.of("username", identifiant, "password", mdp));
        }
    }

    private static String premier(String regex, String texte) {
        Matcher m = Pattern.compile(regex, Pattern.DOTALL).matcher(texte);
        assertThat(m.find()).as("motif trouvé : " + regex).isTrue();
        return m.group(1);
    }

    @Test
    void parcoursEtudiantTuteurResponsable() throws Exception {
        // --- Étudiant : consultation des offres de sa filière
        Navigateur lucas = new Navigateur();
        lucas.connecter("etu.info2", MDP_DEMO);
        String offres = lucas.get("/etudiant/offres").body();
        assertThat(offres).contains("Développeur web Java").doesNotContain("Assistant contrôle de gestion");
        assertThat(lucas.get("/etudiant/offres?motCle=analyste").body())
                .contains("Analyste données").doesNotContain("Développeur web Java");
        assertThat(lucas.get("/etudiant/offres?lieu=lyon").body()).contains("Développeur web Java")
                .doesNotContain("Analyste données");
        String offreId = premier("href=\"/etudiant/offres/(\\d+)\"[^>]*>Développeur web Java", offres);

        // --- Étudiant : candidature
        HttpResponse<String> apresCandidature = lucas.poster("/etudiant/offres/" + offreId,
                "/etudiant/offres/" + offreId + "/candidater", Map.of("lettre", "Je suis motivé."));
        assertThat(apresCandidature.body()).contains("Votre candidature a été déposée").contains("Soumise");

        // --- Tuteur : traitement de la candidature
        Navigateur claire = new Navigateur();
        claire.connecter("tut.technova", MDP_DEMO);
        String pageOffre = claire.get("/tuteur/offres/" + offreId).body();
        String candId = premier("Lucas Martin</td>.*?/tuteur/candidatures/(\\d+)", pageOffre);
        String pageCand = "/tuteur/candidatures/" + candId;
        String action = pageCand + "/traiter";
        assertThat(claire.poster(pageCand, action, Map.of("statut", "RETENUE")).body())
                .as("on ne peut pas sauter l'étape « en étude »").contains("Passage impossible");
        assertThat(claire.poster(pageCand, action, Map.of("statut", "EN_ETUDE")).body()).contains("En étude");
        assertThat(claire.poster(pageCand, action, Map.of("statut", "RETENUE")).body()).contains("Retenue");

        // --- Étudiant : acceptation
        assertThat(lucas.get("/etudiant/candidatures").body()).contains("Accepter le stage");
        HttpResponse<String> accepte = lucas.poster("/etudiant/candidatures",
                "/etudiant/candidatures/" + candId + "/accepter", Map.of());
        assertThat(accepte.body()).contains("Stage accepté").contains("Acceptée");

        // --- Responsable : offre pourvue et taux de placement (1 étudiant placé sur 2 en Informatique)
        Navigateur nadia = new Navigateur();
        nadia.connecter("resp.info", MDP_DEMO);
        String tableau = nadia.get("/responsable/tableau-de-bord").body();
        assertThat(tableau).contains("50,0 %");
        // l'offre compte 2 postes : un seul est attribué, elle reste donc publiée
        assertThat(nadia.get("/responsable/offres/" + offreId).body()).contains("Publiée")
                .doesNotContain("POURVUE");
    }

    @Test
    void responsablePublieOuRefuseUneOffreSoumise() throws Exception {
        Navigateur nadia = new Navigateur();
        nadia.connecter("resp.info", MDP_DEMO);
        String liste = nadia.get("/responsable/offres").body();
        String id = premier("href=\"/responsable/offres/(\\d+)\"[^>]*>Support applicatif", liste);
        String page = "/responsable/offres/" + id;
        assertThat(nadia.poster(page, page + "/refuser", Map.of("motif", "")).body())
                .contains("Le motif du refus est obligatoire");
        assertThat(nadia.poster(page, page + "/refuser", Map.of("motif", "Description insuffisante")).body())
                .doesNotContain("Support applicatif"); // revenue en brouillon : n'apparaît plus

        Navigateur claire = new Navigateur();
        claire.connecter("tut.technova", MDP_DEMO);
        assertThat(claire.get("/tuteur/offres/" + id).body()).contains("Description insuffisante")
                .contains("Brouillon");
    }

    @Test
    void accesRefusesEtAuthentification() throws Exception {
        Navigateur lucas = new Navigateur();
        lucas.connecter("etu.info2", MDP_DEMO);
        assertThat(lucas.get("/tuteur/offres").statusCode()).isEqualTo(403);
        assertThat(lucas.get("/responsable/tableau-de-bord").statusCode()).isEqualTo(403);

        Navigateur intrus = new Navigateur();
        HttpResponse<String> mauvais = intrus.poster("/connexion", "/connexion",
                Map.of("username", "etu.info2", "password", "mauvais"));
        assertThat(mauvais.body()).contains("Identifiant ou mot de passe incorrect");
        assertThat(intrus.get("/etudiant/offres").uri().getPath()).isEqualTo("/connexion");

        // Un tuteur d'une autre entreprise ne voit pas les offres de TechNova
        Navigateur marc = new Navigateur();
        marc.connecter("tut.gestia", MDP_DEMO);
        assertThat(marc.get("/tuteur/offres/1").statusCode()).isEqualTo(403);
        assertThat(marc.get("/tuteur/offres").body()).doesNotContain("Développeur web Java");
    }
}
