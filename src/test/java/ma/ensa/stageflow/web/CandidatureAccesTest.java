package ma.ensa.stageflow.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

class CandidatureAccesTest extends BaseCandidatureTest {

    // T-US05-31 — CA-3
    @Test
    void redirigeUnVisiteur() throws Exception {
        long avant = nombreDeCandidatures();
        MockHttpServletRequestBuilder[] requetes = {
                get(LISTE),
                get(DETAIL, O9_PUBLIEE),
                post(ENVOI, O9_PUBLIEE).param("lettreMotivation", LETTRE).with(csrf()),
                get(MES_CANDIDATURES)
        };

        for (MockHttpServletRequestBuilder requete : requetes) {
            mockMvc.perform(requete)
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/connexion"));
        }

        assertThat(nombreDeCandidatures()).isEqualTo(avant);
    }

    // T-US05-32 — CA-3, EF-02
    @ParameterizedTest
    @ValueSource(strings = {"tuteur.atlas", "resp.gi"})
    void refuseTuteurEtResponsable(String identifiant) throws Exception {
        long avant = nombreDeCandidatures();

        verifierRefus(get(LISTE).with(compte(identifiant)));
        verifierRefus(get(DETAIL, O9_PUBLIEE).with(compte(identifiant)));
        verifierRefus(envoi(O9_PUBLIEE, identifiant, LETTRE));
        verifierRefus(get(MES_CANDIDATURES).with(compte(identifiant)));

        assertThat(nombreDeCandidatures()).isEqualTo(avant);
    }

    // T-US05-33 — CA-3, RG-03
    @ParameterizedTest
    @CsvSource({
            "etu.gind1, 3, API de gestion de stock",
            "etu.gi1, 6, Optimisation d"
    })
    void refuseUneOffreDUneAutreFiliere(String identifiant, long idOffre, String titre) throws Exception {
        verifierOffreInterdite(identifiant, idOffre, titre);
    }

    // T-US05-34 — CA-3, Q-18
    @ParameterizedTest
    @CsvSource({
            "1, Refonte d",
            "2, Application mobile de planning",
            "5, Automatisation des tests"
    })
    void refuseUneOffreNonPubliee(long idOffre, String titre) throws Exception {
        verifierOffreInterdite("etu.gi2", idOffre, titre);
    }

    // T-US05-35 — ENF-01
    @Test
    void refuseUnEnvoiSansJetonCsrf() throws Exception {
        long avant = nombreDeCandidatures();

        mockMvc.perform(post(ENVOI, O9_PUBLIEE).param("lettreMotivation", LETTRE).with(compte("etu.gi2")))
                .andExpect(status().isForbidden());

        assertThat(nombreDeCandidatures()).isEqualTo(avant);
    }

    // T-US05-36 — plan §6
    @Test
    void repond404PourUneOffreInexistante() throws Exception {
        mockMvc.perform(get(DETAIL, 999L).with(compte("etu.gi1"))).andExpect(status().isNotFound());
        mockMvc.perform(envoi(999L, "etu.gi1", LETTRE)).andExpect(status().isNotFound());
    }

    // T-US05-37 — EF-02, ENF-01
    @Test
    void prendLEtudiantDeLaSession() throws Exception {
        mockMvc.perform(envoi(O9_PUBLIEE, "etu.gi2", LETTRE)
                        .param("etudiant.id", "3")
                        .param("etudiantId", "3")
                        .param("identifiant", "etu.gi3"))
                .andExpect(redirectedUrl(MES_CANDIDATURES));

        assertThat(candidatures.findAll())
                .filteredOn(c -> c.getOffre().getId() == O9_PUBLIEE)
                .extracting(c -> c.getEtudiant().getIdentifiant())
                .containsExactly("etu.gi2");
    }

    private void verifierRefus(MockHttpServletRequestBuilder requete) throws Exception {
        mockMvc.perform(requete)
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/acces-refuse"));
    }

    /** Ni lecture ni envoi, et rien de l'offre n'est affiché. */
    private void verifierOffreInterdite(String identifiant, long idOffre, String titre) throws Exception {
        long avant = nombreDeCandidatures();
        long historiqueAvant = nombreDEntreesDHistorique();

        mockMvc.perform(get(DETAIL, idOffre).with(compte(identifiant)))
                .andExpect(status().isForbidden())
                .andExpect(content().string(not(containsString(titre))));
        verifierRefus(envoi(idOffre, identifiant, LETTRE));

        assertThat(nombreDeCandidatures()).isEqualTo(avant);
        assertThat(nombreDEntreesDHistorique()).isEqualTo(historiqueAvant);
    }
}
