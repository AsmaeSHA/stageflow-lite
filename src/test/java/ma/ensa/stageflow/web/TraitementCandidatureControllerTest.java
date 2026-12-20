package ma.ensa.stageflow.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import ma.ensa.stageflow.domaine.StatutCandidature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TraitementCandidatureControllerTest extends BaseTraitementCandidatureTest {

    private static final String RETOUR_C8 = "/tuteur/candidatures/8";
    private static final String RETOUR_C5 = "/tuteur/candidatures/5";

    // T-US06-20 — P1
    @Test
    void afficheLesCandidaturesRecues() throws Exception {
        mockMvc.perform(get("/tuteur/accueil").with(compte("tuteur.atlas")))
                .andExpect(content().string(containsString("href=\"/tuteur/candidatures\"")));

        mockMvc.perform(get(LISTE).with(compte("tuteur.atlas")))
                .andExpect(status().isOk())
                .andExpect(view().name("tuteur/candidatures"))
                .andExpect(content().string(containsString("Étudiant GI 1")))
                .andExpect(content().string(containsString("Étudiant GI 2")))
                .andExpect(content().string(containsString("Étudiant GI 3")))
                .andExpect(content().string(containsString("API de gestion de stock")))
                .andExpect(content().string(containsString("Portail de réservation de salles")))
                .andExpect(content().string(containsString("Retirée")))
                .andExpect(content().string(containsString("href=\"/tuteur/candidatures/2\"")))
                .andExpect(content().string(containsString("href=\"/tuteur/candidatures/3\"")))
                .andExpect(content().string(containsString("href=\"/tuteur/candidatures/5\"")))
                .andExpect(content().string(containsString("href=\"/tuteur/candidatures/8\"")))
                .andExpect(content().string(not(containsString("href=\"/tuteur/candidatures/4\""))))
                .andExpect(content().string(not(containsString("Tableau de suivi de production"))))
                .andExpect(content().string(not(containsString("Supervision de capteurs"))))
                .andExpect(content().string(not(containsString("Automatisation des tests"))))
                .andExpect(content().string(not(containsString("Étudiant GIND 1"))));
    }

    // T-US06-22 — CA-1, P10
    @Test
    void proposeMettreEnEtudeSurUneSoumise() throws Exception {
        mockMvc.perform(get(DETAIL, C8_SOUMISE_ATLAS).with(compte("tuteur.atlas")))
                .andExpect(status().isOk())
                .andExpect(view().name("tuteur/candidature"))
                .andExpect(content().string(containsString("Lettre de motivation fictive pour ce stage.")))
                .andExpect(content().string(containsString("Étudiant GI 2")))
                .andExpect(content().string(containsString("Portail de réservation de salles")))
                .andExpect(content().string(containsString("Historique")))
                .andExpect(content().string(containsString("action=\"/tuteur/candidatures/8/etude\"")))
                .andExpect(content().string(containsString("Mettre en étude")))
                .andExpect(content().string(not(containsString("/retenue"))))
                .andExpect(content().string(not(containsString("/refus"))));
    }

    // T-US06-23 — CA-1, CA-2
    @Test
    void proposeRetenirOuRefuserSurUneCandidatureEnEtude() throws Exception {
        mockMvc.perform(get(DETAIL, C5_EN_ETUDE_ATLAS).with(compte("tuteur.atlas")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"/tuteur/candidatures/5/retenue\"")))
                .andExpect(content().string(containsString("action=\"/tuteur/candidatures/5/refus\"")))
                .andExpect(content().string(containsString("Retenir")))
                .andExpect(content().string(containsString("Refuser")))
                .andExpect(content().string(not(containsString("/etude"))));
    }

    // T-US06-24 — plan.md §10
    @ParameterizedTest
    @CsvSource({
            "tuteur.atlas, 3",
            "tuteur.atlas, 2",
            "tuteur.rif, 6",
            "tuteur.rif, 1"
    })
    void afficheLesStatutsFinauxSansBouton(String identifiant, long id) throws Exception {
        mockMvc.perform(get(DETAIL, id).with(compte(identifiant)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lettre de motivation fictive pour ce stage.")))
                .andExpect(content().string(not(containsString("/etude"))))
                .andExpect(content().string(not(containsString("/retenue"))))
                .andExpect(content().string(not(containsString("/refus"))));
    }

    // T-US06-25 — CA-1
    @Test
    void metEnEtudeDepuisLeFormulaire() throws Exception {
        long historique = nombreDEntreesDHistorique();

        mockMvc.perform(post(ETUDE, C8_SOUMISE_ATLAS).with(compte("tuteur.atlas")).with(csrf()))
                .andExpect(redirectedUrl(RETOUR_C8))
                .andExpect(flash().attributeExists("confirmation"));

        assertThat(statut(C8_SOUMISE_ATLAS)).isEqualTo(StatutCandidature.EN_ETUDE);
        assertThat(nombreDEntreesDHistorique()).isEqualTo(historique + 1);
    }

    // T-US06-26 — CA-1
    @Test
    void retientDepuisLeFormulaire() throws Exception {
        long historique = nombreDEntreesDHistorique();

        mockMvc.perform(post(RETENUE, C5_EN_ETUDE_ATLAS).with(compte("tuteur.atlas")).with(csrf()))
                .andExpect(redirectedUrl(RETOUR_C5))
                .andExpect(flash().attributeExists("confirmation"));

        assertThat(statut(C5_EN_ETUDE_ATLAS)).isEqualTo(StatutCandidature.RETENUE);
        assertThat(nombreDEntreesDHistorique()).isEqualTo(historique + 1);
    }

    // T-US06-27 — CA-2
    @Test
    void refuseDepuisLeFormulaire() throws Exception {
        long historique = nombreDEntreesDHistorique();

        mockMvc.perform(post(REFUS, C5_EN_ETUDE_ATLAS).with(compte("tuteur.atlas")).with(csrf()))
                .andExpect(redirectedUrl(RETOUR_C5))
                .andExpect(flash().attributeExists("confirmation"));

        assertThat(statut(C5_EN_ETUDE_ATLAS)).isEqualTo(StatutCandidature.REFUSEE);
        assertThat(nombreDEntreesDHistorique()).isEqualTo(historique + 1);
    }

    // T-US06-28 — CA-2
    @Test
    void refuseUnPassageNonPrevuAvecUnMessage() throws Exception {
        long historique = nombreDEntreesDHistorique();

        mockMvc.perform(post(RETENUE, C8_SOUMISE_ATLAS).with(compte("tuteur.atlas")).with(csrf()))
                .andExpect(redirectedUrl(RETOUR_C8))
                .andExpect(flash().attributeExists("erreur"))
                .andExpect(flash().attributeCount(1));

        assertThat(statut(C8_SOUMISE_ATLAS)).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(nombreDEntreesDHistorique()).isEqualTo(historique);
    }

    // T-US06-29 — P9
    @Test
    void repond404PourUneCandidatureInconnue() throws Exception {
        mockMvc.perform(get(DETAIL, INCONNUE).with(compte("tuteur.atlas")))
                .andExpect(status().isNotFound());
        mockMvc.perform(post(ETUDE, INCONNUE).with(compte("tuteur.atlas")).with(csrf()))
                .andExpect(status().isNotFound());
        mockMvc.perform(post(RETENUE, INCONNUE).with(compte("tuteur.atlas")).with(csrf()))
                .andExpect(status().isNotFound());
        mockMvc.perform(post(REFUS, INCONNUE).with(compte("tuteur.atlas")).with(csrf()))
                .andExpect(status().isNotFound());
    }
}
