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
import ma.ensa.stageflow.domaine.StatutOffre;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

class ValidationOffreAccesTest extends BaseValidationOffreTest {

    // T-US03-22 — CA-3
    @Test
    void redirigeUnVisiteur() throws Exception {
        long historique = nombreDEntreesDHistorique();

        for (MockHttpServletRequestBuilder requete : quatreRoutes()) {
            mockMvc.perform(requete.with(csrf()))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/connexion"));
        }

        verifierQueRienNAChange(historique);
    }

    // T-US03-23 — CA-3, EF-02
    @ParameterizedTest
    @ValueSource(strings = {"etu.gi1", "tuteur.atlas"})
    void refuseLesAutresRoles(String identifiant) throws Exception {
        long historique = nombreDEntreesDHistorique();

        for (MockHttpServletRequestBuilder requete : quatreRoutes()) {
            verifierLeRefus(requete.with(compte(identifiant)).with(csrf()));
        }

        verifierQueRienNAChange(historique);
    }

    // T-US03-24 — CA-3, ENF-01
    @Test
    void refuseUneAutreFiliere() throws Exception {
        long historique = nombreDEntreesDHistorique();

        for (MockHttpServletRequestBuilder requete : routesDUneOffre(O2_SOUMISE)) {
            verifierLeRefus(requete.with(compte("resp.gind")).with(csrf()));
        }

        verifierQueRienNAChange(historique);
    }

    // T-US03-25 — CA-3
    @Test
    void verifieLaFiliereAvantLeStatut() throws Exception {
        for (MockHttpServletRequestBuilder requete : routesDUneOffre(O3_PUBLIEE)) {
            verifierLeRefus(requete.with(compte("resp.gind")).with(csrf()));
        }

        assertThat(statut(O3_PUBLIEE)).isEqualTo(StatutOffre.PUBLIEE);
    }

    // T-US03-26 — ENF-01
    @Test
    void refuseUnEnvoiSansJetonCsrf() throws Exception {
        long historique = nombreDEntreesDHistorique();

        verifierLeRefus(post(PUBLICATION, O2_SOUMISE).with(compte("resp.gi")));
        verifierLeRefus(post(REFUS, O2_SOUMISE).param("motif", "Motif").with(compte("resp.gi")));

        verifierQueRienNAChange(historique);
    }

    private static List<MockHttpServletRequestBuilder> routesDUneOffre(long id) {
        return List.of(
                get(DETAIL, id),
                post(PUBLICATION, id),
                post(REFUS, id).param("motif", "Motif"));
    }

    private static List<MockHttpServletRequestBuilder> quatreRoutes() {
        return List.of(
                get(LISTE),
                get(DETAIL, O2_SOUMISE),
                post(PUBLICATION, O2_SOUMISE),
                post(REFUS, O2_SOUMISE).param("motif", "Motif"));
    }

    // Le refus renvoie vers la page dédiée : rien de la ressource n'est écrit dans la réponse
    private void verifierLeRefus(MockHttpServletRequestBuilder requete) throws Exception {
        mockMvc.perform(requete)
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/acces-refuse"))
                .andExpect(content().string(""));
    }

    private void verifierQueRienNAChange(long historique) {
        assertThat(statut(O2_SOUMISE)).isEqualTo(StatutOffre.SOUMISE);
        assertThat(nombreDEntreesDHistorique()).isEqualTo(historique);
    }
}
