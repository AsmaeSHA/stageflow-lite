package ma.ensa.stageflow.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

class TableauDeBordAccesTest extends BaseTableauDeBordTest {

    // T-US08-22 — CA-3
    @Test
    void redirigeUnVisiteur() throws Exception {
        for (MockHttpServletRequestBuilder requete : List.of(get(TABLEAU, GI), get(RACCOURCI))) {
            mockMvc.perform(requete)
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/connexion"));
        }
    }

    // T-US08-23 — CA-3, EF-02
    @ParameterizedTest
    @ValueSource(strings = {"etu.gi1", "tuteur.atlas"})
    void refuseLesAutresRoles(String identifiant) throws Exception {
        for (MockHttpServletRequestBuilder requete : List.of(get(TABLEAU, GI), get(RACCOURCI))) {
            verifierLeRefus(requete.with(compte(identifiant)));
        }
    }

    // T-US08-24 — CA-3, ENF-01
    @Test
    void refuseUneAutreFiliere() throws Exception {
        verifierLeRefus(get(TABLEAU, GI).with(compte("resp.gind")));
        verifierLeRefus(get(TABLEAU, GIND).with(compte("resp.gi")));
    }

    // T-US08-26 — plan §3, E8
    @Test
    void neProposeAucuneRouteDEcriture() throws Exception {
        long historique = nombreDEntreesDHistorique();

        mockMvc.perform(post(TABLEAU, GI).with(compte("resp.gi")).with(csrf()))
                .andExpect(status().isMethodNotAllowed());

        assertThat(nombreDEntreesDHistorique()).isEqualTo(historique);
    }

    // Le refus renvoie vers la page dédiée : rien de la ressource n'est écrit dans la réponse
    private void verifierLeRefus(MockHttpServletRequestBuilder requete) throws Exception {
        mockMvc.perform(requete)
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/acces-refuse"))
                .andExpect(content().string(""));
    }
}
