package ma.ensa.stageflow.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CandidatureControllerTest extends BaseCandidatureTest {

    private static final String DOUBLON = "Vous avez déjà candidaté à cette offre.";
    private static final String LIMITE = "Vous avez déjà 5 candidatures actives (maximum).";
    private static final String DEJA_ACCEPTE =
            "Vous avez déjà accepté un stage : vous ne pouvez plus candidater.";

    // T-US05-21 — CA-3, EF-02
    @Test
    void afficheLesOffresOuvertes() throws Exception {
        mockMvc.perform(get(LISTE).with(compte("etu.gi1")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("API de gestion de stock")))
                .andExpect(content().string(containsString("href=\"/etudiant/offres/3\"")))
                .andExpect(content().string(containsString("href=\"/etudiant/offres/10\"")))
                .andExpect(content().string(not(containsString("atelier"))))
                .andExpect(content().string(not(containsString("Refonte"))))
                .andExpect(content().string(not(containsString("Application mobile de planning"))))
                .andExpect(content().string(not(containsString("Automatisation des tests"))));
        mockMvc.perform(get(LISTE).with(compte("etu.gind1")))
                .andExpect(content().string(containsString("href=\"/etudiant/offres/6\"")))
                .andExpect(content().string(not(containsString("href=\"/etudiant/offres/3\""))));
    }

    // T-US05-22 — CA-1, ENF-04
    @Test
    void afficheLOffreAvecLeFormulaire() throws Exception {
        mockMvc.perform(get(DETAIL, O9_PUBLIEE).with(compte("etu.gi2")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Outil de gestion des tickets")))
                .andExpect(content().string(containsString("action=\"/etudiant/offres/9/candidature\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andExpect(content().string(containsString("<label for=\"lettreMotivation\"")))
                .andExpect(content().string(containsString("id=\"lettreMotivation\"")))
                .andExpect(content().string(containsString("<button type=\"submit\"")));
    }

    // T-US05-23 — CA-1
    @Test
    void confirmeLaCandidature() throws Exception {
        long avant = nombreDeCandidatures();

        mockMvc.perform(envoi(O9_PUBLIEE, "etu.gi2", LETTRE))
                .andExpect(redirectedUrl(MES_CANDIDATURES))
                .andExpect(flash().attribute("confirmation", "Candidature envoyée."));

        assertThat(nombreDeCandidatures()).isEqualTo(avant + 1);
        mockMvc.perform(get(MES_CANDIDATURES).with(compte("etu.gi2"))
                        .flashAttr("confirmation", "Candidature envoyée."))
                .andExpect(content().string(containsString("Candidature envoyée.")))
                .andExpect(content().string(containsString("Outil de gestion des tickets")));
    }

    // T-US05-24 — EF-02
    @Test
    void afficheMesCandidatures() throws Exception {
        mockMvc.perform(get(MES_CANDIDATURES).with(compte("etu.gi2")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("API de gestion de stock")))
                .andExpect(content().string(containsString("Supervision de capteurs")))
                .andExpect(content().string(containsString("retenue")))
                .andExpect(content().string(containsString("soumise")))
                .andExpect(content().string(containsString("en étude")))
                .andExpect(content().string(not(containsString("Automatisation des tests"))))
                .andExpect(content().string(not(containsString("<button"))));
    }

    // T-US05-25 — CA-2
    @Test
    void afficheLeRefusDUnDoublon() throws Exception {
        verifierRefus(O3_PUBLIEE, "etu.gi2", DOUBLON);
    }

    // T-US05-26 — CA-2
    @Test
    void afficheLeRefusDeLaSixieme() throws Exception {
        mockMvc.perform(envoi(O9_PUBLIEE, "etu.gi2", LETTRE)).andExpect(redirectedUrl(MES_CANDIDATURES));

        verifierRefus(O10_PUBLIEE, "etu.gi2", LIMITE);
    }

    // T-US05-27 — CA-4
    @Test
    void afficheLeRefusApresUnStageAccepte() throws Exception {
        verifierRefus(O4_PUBLIEE, "etu.gi1", DEJA_ACCEPTE);
    }

    // T-US05-28 — EF-06, Q-16
    @ParameterizedTest
    @MethodSource("lettresInvalides")
    void reafficheLeFormulaireSiLaLettreEstInvalide(String lettre, String message) throws Exception {
        long avant = nombreDeCandidatures();
        long historiqueAvant = nombreDEntreesDHistorique();

        mockMvc.perform(envoi(O9_PUBLIEE, "etu.gi2", lettre))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiant/offre"))
                .andExpect(model().attributeHasFieldErrors("candidature", "lettreMotivation"))
                .andExpect(content().string(containsString(message)));

        assertThat(nombreDeCandidatures()).isEqualTo(avant);
        assertThat(nombreDEntreesDHistorique()).isEqualTo(historiqueAvant);
    }

    static Stream<Arguments> lettresInvalides() {
        String obligatoire = "La lettre de motivation est obligatoire";
        return Stream.of(
                Arguments.of("", obligatoire),
                Arguments.of("   ", obligatoire),
                Arguments.of("a".repeat(4001), "La lettre de motivation ne doit pas dépasser 4000 caractères"));
    }

    // T-US05-29 — Q-16
    @Test
    void compteUnRetourALaLignePourUnCaractere() throws Exception {
        String lettre = "a".repeat(1999) + "\r\n" + "a".repeat(2000);

        mockMvc.perform(envoi(O9_PUBLIEE, "etu.gi2", lettre))
                .andExpect(redirectedUrl(MES_CANDIDATURES));
    }

    // T-US05-30 — plan §3
    @Test
    void proposeLesLiensDepuisLAccueil() throws Exception {
        mockMvc.perform(get("/etudiant/accueil").with(compte("etu.gi1")))
                .andExpect(content().string(containsString("href=\"/etudiant/offres\"")))
                .andExpect(content().string(containsString("href=\"/etudiant/candidatures\"")));
    }

    /** Retour à l'offre avec le message, affiché par la vue, sans rien enregistrer. */
    private void verifierRefus(long idOffre, String identifiant, String message) throws Exception {
        long avant = nombreDeCandidatures();

        mockMvc.perform(envoi(idOffre, identifiant, LETTRE))
                .andExpect(redirectedUrl("/etudiant/offres/" + idOffre))
                .andExpect(flash().attribute("erreur", message));

        assertThat(nombreDeCandidatures()).isEqualTo(avant);
        mockMvc.perform(get(DETAIL, idOffre).with(compte(identifiant)).flashAttr("erreur", message))
                .andExpect(content().string(containsString(message)));
    }
}
