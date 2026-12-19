package com.stageflow.e2e;

import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Parcours de bout en bout par HTTP réel (serveur démarré sur un port aléatoire) :
 * tuteur crée et soumet → responsable publie → étudiant candidate → tuteur traite → étudiant accepte → tableau de bord.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ParcoursCompletE2ETest {
    @LocalServerPort int port;

    /** Navigateur minimal : cookies de session + jeton CSRF extrait des formulaires. */
    class Navigateur {
        final HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager())
                .followRedirects(HttpClient.Redirect.NEVER).build();

        HttpResponse<String> get(String chemin) throws Exception {
            return suivre(client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + chemin)).GET().build(),
                    HttpResponse.BodyHandlers.ofString()));
        }

        HttpResponse<String> post(String chemin, Map<String, String> champs) throws Exception {
            return post(chemin, champs, null);
        }

        HttpResponse<String> post(String chemin, Map<String, String> champs, String referer) throws Exception {
            String body = champs.entrySet().stream()
                    .map(e -> enc(e.getKey()) + "=" + enc(e.getValue())).reduce((a, b) -> a + "&" + b).orElse("");
            HttpRequest.Builder req = HttpRequest.newBuilder(URI.create("http://localhost:" + port + chemin))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body));
            if (referer != null) req.header("Referer", "http://localhost:" + port + referer);
            return suivre(client.send(req.build(), HttpResponse.BodyHandlers.ofString()));
        }

        /** POST en récupérant d'abord le jeton CSRF sur la page indiquée. */
        HttpResponse<String> soumettre(String pageDuFormulaire, String chemin, Map<String, String> champs) throws Exception {
            String csrf = jeton(get(pageDuFormulaire).body());
            var tous = new java.util.HashMap<>(champs);
            tous.put("_csrf", csrf);
            return post(chemin, tous, pageDuFormulaire);
        }

        HttpResponse<String> suivre(HttpResponse<String> r) throws Exception {
            int n = 0;
            while (r.statusCode() / 100 == 3 && n++ < 5) {
                String loc = r.headers().firstValue("Location").orElseThrow();
                URI u = URI.create("http://localhost:" + port).resolve(loc);
                r = client.send(HttpRequest.newBuilder(u).GET().build(), HttpResponse.BodyHandlers.ofString());
            }
            return r;
        }

        void connexion(String identifiant) throws Exception {
            String csrf = jeton(get("/login").body());
            HttpResponse<String> r = post("/login", Map.of("username", identifiant, "password", "demo1234", "_csrf", csrf));
            assertEquals(200, r.statusCode());
            assertTrue(r.body().contains("Déconnexion"), "connexion échouée pour " + identifiant);
        }
    }

    static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }

    static String jeton(String html) {
        Matcher m = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"").matcher(html);
        assertTrue(m.find(), "jeton CSRF introuvable");
        return m.group(1);
    }

    static String premierId(String html, String motif) {
        Matcher m = Pattern.compile(motif).matcher(html);
        assertTrue(m.find(), "motif introuvable : " + motif);
        return m.group(1);
    }

    @Test
    void parcoursCompletDeLOffreAuPlacement() throws Exception {
        Navigateur tuteur = new Navigateur();
        Navigateur resp = new Navigateur();
        Navigateur etu = new Navigateur();

        // 1. Le tuteur crée une offre (brouillon) et la soumet
        tuteur.connexion("tuteur.boreal");
        String idInfo = premierId(tuteur.get("/tuteur/offres/nouvelle").body(), "<option value=\"(\\d+)\">Informatique");
        HttpResponse<String> cree = tuteur.soumettre("/tuteur/offres/nouvelle", "/tuteur/offres", Map.of(
                "titre", "Stage E2E sécurité", "description", "Audit applicatif", "filiereId", idInfo,
                "dureeSemaines", "10", "lieu", "Bordeaux", "nombrePostes", "1"));
        assertEquals(200, cree.statusCode());
        assertTrue(cree.body().contains("Brouillon"));
        String offreId = premierId(cree.body(), "/tuteur/offres/(\\d+)/soumettre");
        HttpResponse<String> soumise = tuteur.soumettre("/tuteur/offres/" + offreId, "/tuteur/offres/" + offreId + "/soumettre", Map.of());
        assertTrue(soumise.body().contains("Soumise"));

        // 2. L'étudiant ne la voit pas encore
        etu.connexion("hugo.bernard");
        assertFalse(etu.get("/etudiant/offres?q=E2E").body().contains("Stage E2E sécurité"));

        // 3. Le responsable de la filière Informatique la publie
        resp.connexion("resp.info");
        String detailResp = resp.get("/responsable/offres/" + offreId).body();
        assertTrue(detailResp.contains("Publier l'offre"));
        HttpResponse<String> publiee = resp.soumettre("/responsable/offres/" + offreId, "/responsable/offres/" + offreId + "/publier", Map.of());
        assertTrue(publiee.body().contains("Publiée"));

        // 4. L'étudiant la trouve (mot-clé + lieu) et candidate
        String liste = etu.get("/etudiant/offres?q=E2E&lieu=bordeaux").body();
        assertTrue(liste.contains("Stage E2E sécurité"));
        HttpResponse<String> candid = etu.soumettre("/etudiant/offres/" + offreId, "/etudiant/offres/" + offreId + "/candidature",
                Map.of("lettre", "Je souhaite apprendre la sécurité applicative."));
        assertTrue(candid.body().contains("Votre candidature a été envoyée"));
        // une seconde candidature est refusée avec un message
        HttpResponse<String> doublon = etu.soumettre("/etudiant/offres/" + offreId, "/etudiant/offres/" + offreId + "/candidature",
                Map.of("lettre", "Encore"));
        assertTrue(doublon.body().contains("déjà candidaté"), doublon.body());

        // 5. Le tuteur traite la candidature : étude puis retenue
        String page = tuteur.get("/tuteur/offres/" + offreId).body();
        String candId = premierId(page, "/tuteur/candidatures/(\\d+)/etude");
        tuteur.soumettre("/tuteur/offres/" + offreId, "/tuteur/candidatures/" + candId + "/etude", Map.of());
        HttpResponse<String> retenue = tuteur.soumettre("/tuteur/offres/" + offreId, "/tuteur/candidatures/" + candId + "/retenir", Map.of());
        assertTrue(retenue.body().contains("Retenue"));

        // 6. L'étudiant accepte : ses autres candidatures sont retirées, l'offre est pourvue
        HttpResponse<String> acceptee = etu.soumettre("/etudiant/candidatures", "/etudiant/candidatures/" + candId + "/accepter", Map.of());
        assertTrue(acceptee.body().contains("Stage accepté"));
        assertTrue(acceptee.body().contains("Acceptée"));
        assertFalse(acceptee.body().contains("Retirer</button>"), "plus aucune candidature active");
        assertTrue(tuteur.get("/tuteur/offres/" + offreId).body().contains("Pourvue"));

        // 7. Le tableau de bord reflète le placement
        String tdb = resp.get("/responsable/dashboard").body();
        String taux = premierId(tdb, "id=\"taux-placement\">([^<]*)<");
        assertEquals("33,3 %", taux.replace('.', ','));
    }

    @Test
    void refusAvecMotifPuisAccesInterdit() throws Exception {
        Navigateur tuteur = new Navigateur();
        Navigateur resp = new Navigateur();
        tuteur.connexion("tuteur.altea");
        String idGestion = premierId(tuteur.get("/tuteur/offres/nouvelle").body(), "<option value=\"(\\d+)\">Gestion");
        HttpResponse<String> cree = tuteur.soumettre("/tuteur/offres/nouvelle", "/tuteur/offres", Map.of(
                "titre", "Stage E2E refus", "description", "Mission", "filiereId", idGestion,
                "dureeSemaines", "6", "lieu", "Lille", "nombrePostes", "1"));
        String id = premierId(cree.body(), "/tuteur/offres/(\\d+)/soumettre");
        tuteur.soumettre("/tuteur/offres/" + id, "/tuteur/offres/" + id + "/soumettre", Map.of());

        // le responsable d'une autre filière est refusé
        resp.connexion("resp.info");
        assertEquals(403, resp.get("/responsable/offres/" + id).statusCode());
        // celui de la bonne filière refuse avec un motif
        Navigateur respGestion = new Navigateur();
        respGestion.connexion("resp.gestion");
        HttpResponse<String> refus = respGestion.soumettre("/responsable/offres/" + id, "/responsable/offres/" + id + "/refuser",
                Map.of("motif", "Missions insuffisamment décrites"));
        assertTrue(refus.body().contains("Offre refusée"));
        String detail = tuteur.get("/tuteur/offres/" + id).body();
        assertTrue(detail.contains("Brouillon"));
        assertTrue(detail.contains("Missions insuffisamment décrites"));
    }

    @Test
    void mauvaisMotDePasse() throws Exception {
        Navigateur n = new Navigateur();
        String csrf = jeton(n.get("/login").body());
        HttpResponse<String> r = n.post("/login", Map.of("username", "lea.martin", "password", "faux", "_csrf", csrf));
        assertTrue(r.body().contains("Identifiant ou mot de passe incorrect"));
    }
}
