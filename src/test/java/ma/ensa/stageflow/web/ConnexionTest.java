package ma.ensa.stageflow.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import ma.ensa.stageflow.domaine.Entreprise;
import ma.ensa.stageflow.domaine.Filiere;
import ma.ensa.stageflow.domaine.Role;
import ma.ensa.stageflow.domaine.Utilisateur;
import ma.ensa.stageflow.persistance.EntrepriseRepository;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ConnexionTest {

    private static final String IDENTIFIANT = "compte.test";

    // Mot de passe aléatoire : aucun mot de passe n'est écrit dans le code
    private final String motDePasse = UUID.randomUUID().toString();

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PasswordEncoder encodeur;
    @Autowired
    private UtilisateurRepository utilisateurs;
    @Autowired
    private FiliereRepository filieres;
    @Autowired
    private EntrepriseRepository entreprises;

    // T-US01-07 — CA-1
    @ParameterizedTest
    @CsvSource({
            "ETUDIANT, /etudiant/accueil",
            "TUTEUR, /tuteur/accueil",
            "RESPONSABLE, /responsable/accueil"
    })
    void connecteEtRedirigeVersLAccueilDuRole(Role role, String accueil) throws Exception {
        creerCompte(role);

        mockMvc.perform(formLogin("/connexion")
                        .user("identifiant", IDENTIFIANT)
                        .password("motDePasse", motDePasse))
                .andExpect(authenticated().withUsername(IDENTIFIANT).withRoles(role.name()))
                .andExpect(redirectedUrl(accueil));
    }

    // T-US01-08 — CA-1
    @Test
    void refuseUnMotDePasseIncorrect() throws Exception {
        creerCompte(Role.ETUDIANT);
        MockHttpSession session = new MockHttpSession();

        seConnecter(IDENTIFIANT, "incorrect", session)
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/connexion?erreur"));

        mockMvc.perform(get("/etudiant/accueil").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/connexion"));
    }

    // T-US01-09 — CA-1, ENF-01
    @Test
    void refuseUnIdentifiantInconnuDeLaMemeFacon() throws Exception {
        seConnecter("inconnu", motDePasse, new MockHttpSession())
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/connexion?erreur"));
    }

    // T-US01-10 — CA-1
    @Test
    void afficheLeMessageDErreur() throws Exception {
        mockMvc.perform(get("/connexion?erreur"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        org.hamcrest.Matchers.containsString("Identifiant ou mot de passe incorrect")));
    }

    // T-US01-11 — ENF-01
    @Test
    void refuseUneConnexionSansJetonCsrf() throws Exception {
        creerCompte(Role.ETUDIANT);

        mockMvc.perform(post("/connexion").param("identifiant", IDENTIFIANT).param("motDePasse", motDePasse))
                .andExpect(status().isForbidden())
                .andExpect(unauthenticated());
    }

    // T-US01-12 — EF-01
    @Test
    void deconnecteLUtilisateur() throws Exception {
        creerCompte(Role.ETUDIANT);
        MockHttpSession session = new MockHttpSession();
        MockHttpSession connectee = (MockHttpSession) seConnecter(IDENTIFIANT, motDePasse, session)
                .andExpect(authenticated())
                .andReturn().getRequest().getSession(false);
        assertThat(connectee).isNotNull();

        mockMvc.perform(post("/deconnexion").session(connectee).with(csrf()))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrlPattern("/connexion*"));

        assertThat(connectee.isInvalid()).isTrue();
    }

    private ResultActions seConnecter(String identifiant, String saisi, MockHttpSession session) throws Exception {
        return mockMvc.perform(post("/connexion")
                .session(session)
                .param("identifiant", identifiant)
                .param("motDePasse", saisi)
                .with(csrf()));
    }

    private void creerCompte(Role role) {
        Filiere filiere = role == Role.TUTEUR ? null : filieres.save(new Filiere("TEST", "Filière de test"));
        Entreprise entreprise = role == Role.TUTEUR
                ? entreprises.save(new Entreprise("Entreprise de test"))
                : null;
        utilisateurs.save(new Utilisateur(IDENTIFIANT, encodeur.encode(motDePasse), "Compte de test", role,
                filiere, entreprise));
    }
}
