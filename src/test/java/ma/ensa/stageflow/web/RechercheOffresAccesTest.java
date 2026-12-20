package ma.ensa.stageflow.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Droits d'accès à la liste recherchée et au détail d'une offre (US-04, EF-02, ENF-01). */
class RechercheOffresAccesTest extends BaseCandidatureTest {

    // T-US04-29 — EF-02
    @Test
    void redirigeUnVisiteurVersLaConnexion() throws Exception {
        mockMvc.perform(get(LISTE).param("motCle", "stock"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/connexion"));
    }

    // T-US04-30 — EF-02
    @ParameterizedTest
    @ValueSource(strings = {"tuteur.atlas", "resp.gi"})
    void refuseTuteurEtResponsableSurLaListe(String identifiant) throws Exception {
        verifierRefusDeRole(get(LISTE).param("motCle", "stock").param("lieu", "Casablanca")
                .with(compte(identifiant)));
    }

    // T-US04-31 — EF-02, ENF-01
    @Test
    void ignoreUneFiliereFournieParLeClient() throws Exception {
        mockMvc.perform(get(LISTE).param("idFiliere", "2").param("filiere", "2").with(compte("etu.gi1")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/etudiant/offres/3\"")))
                .andExpect(content().string(not(containsString("href=\"/etudiant/offres/6\""))))
                .andExpect(content().string(not(containsString("Optimisation"))));
    }

    // T-US04-32 — CA-3
    @Test
    void ouvreLeDetailDUneOffreDeSaFiliere() throws Exception {
        mockMvc.perform(get(DETAIL, O3_PUBLIEE).with(compte("etu.gi1")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("API de gestion de stock")));
    }

    // T-US04-33 — CA-3
    @ParameterizedTest
    @CsvSource({
            "etu.gind1, 3, API de gestion de stock",
            "etu.gi1, 6, Optimisation"
    })
    void refuseLeDetailDUneAutreFiliere(String identifiant, long idOffre, String titre) throws Exception {
        verifierDetailInterdit(identifiant, idOffre, titre);
    }

    // T-US04-34 — CA-3
    @ParameterizedTest
    @CsvSource({
            "1, Refonte",
            "2, Application mobile de planning",
            "5, Automatisation des tests"
    })
    void refuseLeDetailDUneOffreNonPubliee(long idOffre, String titre) throws Exception {
        verifierDetailInterdit("etu.gi1", idOffre, titre);
    }

    // T-US04-35 — CA-3
    @Test
    void repond404PourUneOffreInexistante() throws Exception {
        mockMvc.perform(get(DETAIL, 9999L).with(compte("etu.gi1")))
                .andExpect(status().isNotFound());
    }

    // T-US04-36 — CA-3, EF-02
    @Test
    void refuseLeDetailAuTuteurEtAuResponsableEtRedirigeLeVisiteur() throws Exception {
        verifierRefusDeRole(get(DETAIL, O3_PUBLIEE).with(compte("tuteur.atlas")));
        verifierRefusDeRole(get(DETAIL, O3_PUBLIEE).with(compte("resp.gi")));
        mockMvc.perform(get(DETAIL, O3_PUBLIEE))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/connexion"));
    }

    // T-US04-37 — CA-3, ENF-01
    @Test
    void laPageDeRefusNeMontrePasLaRessource() throws Exception {
        mockMvc.perform(get(DETAIL, 6L).with(compte("etu.gi1")))
                .andExpect(status().isForbidden())
                .andExpect(content().string(not(containsString("Optimisation"))))
                .andExpect(content().string(not(containsString("Étudier et améliorer les flux"))));
    }

    private void verifierRefusDeRole(MockHttpServletRequestBuilder requete) throws Exception {
        mockMvc.perform(requete)
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/acces-refuse"));
    }

    private void verifierDetailInterdit(String identifiant, long idOffre, String titre) throws Exception {
        mockMvc.perform(get(DETAIL, idOffre).with(compte(identifiant)))
                .andExpect(status().isForbidden())
                .andExpect(content().string(not(containsString(titre))));
    }
}
