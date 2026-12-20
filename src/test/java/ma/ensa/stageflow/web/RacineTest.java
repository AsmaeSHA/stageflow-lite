package ma.ensa.stageflow.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class RacineTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserDetailsService comptes;

    // T-US01-35 — CA-3
    @Test
    void redirigeUnVisiteurVersLaConnexion() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/connexion"));
    }

    // T-US01-36 — CA-1
    @ParameterizedTest
    @CsvSource({
            "etu.gi1, /etudiant/accueil",
            "tuteur.atlas, /tuteur/accueil",
            "resp.gi, /responsable/accueil"
    })
    void redirigeUnUtilisateurConnecteVersLAccueilDeSonRole(String identifiant, String accueil) throws Exception {
        mockMvc.perform(get("/").with(user(comptes.loadUserByUsername(identifiant))))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(accueil));
    }
}
