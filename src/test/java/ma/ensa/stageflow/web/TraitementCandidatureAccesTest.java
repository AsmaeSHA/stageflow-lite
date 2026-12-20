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
import ma.ensa.stageflow.domaine.StatutCandidature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

class TraitementCandidatureAccesTest extends BaseTraitementCandidatureTest {

    // T-US06-30 — CA-3
    @Test
    void redirigeUnVisiteur() throws Exception {
        long historique = nombreDEntreesDHistorique();

        for (MockHttpServletRequestBuilder requete : cinqRoutes()) {
            mockMvc.perform(requete.with(csrf()))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/connexion"));
        }

        verifierQueRienNAChange(historique);
    }

    // T-US06-31 — CA-3, EF-02
    @ParameterizedTest
    @ValueSource(strings = {"etu.gi1", "resp.gi"})
    void refuseLesAutresRoles(String identifiant) throws Exception {
        long historique = nombreDEntreesDHistorique();

        for (MockHttpServletRequestBuilder requete : cinqRoutes()) {
            verifierLeRefus(requete.with(compte(identifiant)).with(csrf()));
        }

        verifierQueRienNAChange(historique);
    }

    // T-US06-32 — CA-3, ENF-01
    @Test
    void refuseUneAutreEntreprise() throws Exception {
        long historique = nombreDEntreesDHistorique();

        for (MockHttpServletRequestBuilder requete : routesDUneCandidature(C8_SOUMISE_ATLAS)) {
            verifierLeRefus(requete.with(compte("tuteur.rif")).with(csrf()));
        }
        for (MockHttpServletRequestBuilder requete : routesDUneCandidature(C4_SOUMISE_RIF)) {
            verifierLeRefus(requete.with(compte("tuteur.atlas")).with(csrf()));
        }

        verifierQueRienNAChange(historique);
        assertThat(statut(C4_SOUMISE_RIF)).isEqualTo(StatutCandidature.SOUMISE);
    }

    // T-US06-33 — CA-3
    @Test
    void verifieLEntrepriseAvantLeStatut() throws Exception {
        long historique = nombreDEntreesDHistorique();

        for (MockHttpServletRequestBuilder requete : routesDUneCandidature(C3_RETENUE_ATLAS)) {
            verifierLeRefus(requete.with(compte("tuteur.rif")).with(csrf()));
        }

        assertThat(statut(C3_RETENUE_ATLAS)).isEqualTo(StatutCandidature.RETENUE);
        assertThat(nombreDEntreesDHistorique()).isEqualTo(historique);
    }

    // T-US06-34 — ENF-01
    @Test
    void refuseUnEnvoiSansJetonCsrf() throws Exception {
        long historique = nombreDEntreesDHistorique();

        verifierLeRefus(post(ETUDE, C8_SOUMISE_ATLAS).with(compte("tuteur.atlas")));
        verifierLeRefus(post(RETENUE, C8_SOUMISE_ATLAS).with(compte("tuteur.atlas")));
        verifierLeRefus(post(REFUS, C8_SOUMISE_ATLAS).with(compte("tuteur.atlas")));

        verifierQueRienNAChange(historique);
    }

    private static List<MockHttpServletRequestBuilder> routesDUneCandidature(long id) {
        return List.of(get(DETAIL, id), post(ETUDE, id), post(RETENUE, id), post(REFUS, id));
    }

    private static List<MockHttpServletRequestBuilder> cinqRoutes() {
        return List.of(
                get(LISTE),
                get(DETAIL, C8_SOUMISE_ATLAS),
                post(ETUDE, C8_SOUMISE_ATLAS),
                post(RETENUE, C8_SOUMISE_ATLAS),
                post(REFUS, C8_SOUMISE_ATLAS));
    }

    // Le refus renvoie vers la page dédiée : rien de la ressource n'est écrit dans la réponse
    private void verifierLeRefus(MockHttpServletRequestBuilder requete) throws Exception {
        mockMvc.perform(requete)
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/acces-refuse"))
                .andExpect(content().string(""));
    }

    private void verifierQueRienNAChange(long historique) {
        assertThat(statut(C8_SOUMISE_ATLAS)).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(nombreDEntreesDHistorique()).isEqualTo(historique);
    }
}
