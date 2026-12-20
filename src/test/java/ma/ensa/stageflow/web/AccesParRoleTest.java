package ma.ensa.stageflow.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest
@AutoConfigureMockMvc
class AccesParRoleTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserDetailsService comptes;

    // T-US01-13 — CA-3
    @ParameterizedTest
    @ValueSource(strings = {"/etudiant/accueil", "/tuteur/accueil", "/responsable/accueil", "/page-inconnue"})
    void redirigeUnVisiteurVersLaConnexion(String url) throws Exception {
        mockMvc.perform(get(url))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/connexion"))
                .andExpect(content().string(""));
    }

    // T-US01-14 — CA-3
    @ParameterizedTest
    @CsvSource({
            "etu.gi1, /tuteur/accueil, Espace tuteur",
            "etu.gi1, /responsable/accueil, Espace responsable",
            "tuteur.atlas, /etudiant/accueil, Espace étudiant",
            "tuteur.atlas, /responsable/accueil, Espace responsable",
            "resp.gi, /etudiant/accueil, Espace étudiant",
            "resp.gi, /tuteur/accueil, Espace tuteur"
    })
    void refuseLaPageDUnAutreRole(String identifiant, String url, String titre) throws Exception {
        mockMvc.perform(get(url).with(compte(identifiant)))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/acces-refuse"))
                .andExpect(content().string(not(containsString(titre))));
    }

    // T-US01-15 — CA-1, CA-3
    @ParameterizedTest
    @CsvSource({
            "etu.gi1, /etudiant/accueil, Espace étudiant, Étudiant GI 1",
            "tuteur.atlas, /tuteur/accueil, Espace tuteur, Tuteur Atlas",
            "resp.gi, /responsable/accueil, Espace responsable, Responsable GI"
    })
    void ouvreLAccueilDeSonRole(String identifiant, String url, String titre, String nom) throws Exception {
        mockMvc.perform(get(url).with(compte(identifiant)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(titre)))
                .andExpect(content().string(containsString(nom)));
    }

    // T-US01-16 — CA-3
    @Test
    void afficheUnRefusExplicite() throws Exception {
        mockMvc.perform(get("/acces-refuse").with(compte("etu.gi1")))
                .andExpect(content().string(containsString("Accès refusé")));
    }

    // Compte de démonstration chargé par le UserDetailsService, sans mot de passe
    private RequestPostProcessor compte(String identifiant) {
        return user(comptes.loadUserByUsername(identifiant));
    }
}
