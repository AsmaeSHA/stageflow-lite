package ma.ensa.stageflow.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;
import ma.ensa.stageflow.domaine.Filiere;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OffreControllerTest {

    private static final long O1_BROUILLON_ATLAS = 1L;
    private static final long O2_SOUMISE_ATLAS = 2L;
    private static final String LISTE = "/tuteur/offres";
    private static final String DETAIL = "/tuteur/offres/";
    private static final String TITRE_CREE = "Offre créée par le test";
    private static final String ATLAS = "tuteur.atlas";
    private static final String RIF = "tuteur.rif";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserDetailsService comptes;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private HistoriqueStatutRepository historiques;
    @Autowired
    private FiliereRepository filieres;

    private RequestPostProcessor compte(String identifiant) {
        return user(comptes.loadUserByUsername(identifiant));
    }

    private String idFiliere(String code) {
        return filieres.findAll().stream()
                .filter(f -> f.getCode().equals(code))
                .map(Filiere::getId)
                .findFirst().orElseThrow().toString();
    }

    /** Formulaire d'offre valide ; les tests en altèrent un champ à la fois. */
    private MockHttpServletRequestBuilder avecFormulaireValide(MockHttpServletRequestBuilder requete) {
        return requete.param("titre", TITRE_CREE)
                .param("description", "Description de l'offre")
                .param("idFiliere", idFiliere("GI"))
                .param("dureeSemaines", "12")
                .param("lieu", "Rabat")
                .param("nombrePostes", "2");
    }

    /** Formulaire valide dont le champ testé est remplacé (et non ajouté) par la valeur donnée. */
    private MockHttpServletRequestBuilder avecFormulaireValideSauf(MockHttpServletRequestBuilder requete,
                                                                   String champ, String valeur) {
        Map<String, String> champs = new LinkedHashMap<>();
        champs.put("titre", TITRE_CREE);
        champs.put("description", "Description de l'offre");
        champs.put("idFiliere", idFiliere("GI"));
        champs.put("dureeSemaines", "12");
        champs.put("lieu", "Rabat");
        champs.put("nombrePostes", "2");
        champs.put(champ, valeur);
        champs.forEach(requete::param);
        return requete;
    }

    private Offre offre(long id) {
        return offres.findById(id).orElseThrow();
    }

    private long nombreDOffresCreees() {
        return offres.findAll().stream().filter(o -> TITRE_CREE.equals(o.getTitre())).count();
    }

    // T-US02-20 — CA-1, EF-02
    @Test
    void afficheLaListeDeSesOffres() throws Exception {
        mockMvc.perform(get(LISTE).with(compte(ATLAS)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Refonte")))
                .andExpect(content().string(containsString("API de gestion de stock")))
                .andExpect(content().string(not(containsString("Tableau de suivi de production"))));
    }

    // T-US02-21 — CA-1
    @Test
    void creeUneOffreEtRedirige() throws Exception {
        mockMvc.perform(avecFormulaireValide(post(LISTE)).with(compte(ATLAS)).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/tuteur/offres/*"));

        assertThat(offres.findAll()).filteredOn(o -> TITRE_CREE.equals(o.getTitre()))
                .singleElement()
                .satisfies(o -> assertThat(o.getStatut()).isEqualTo(StatutOffre.BROUILLON));
    }

    // T-US02-22 — EF-02, ENF-01
    @Test
    void ignoreUneEntrepriseForgee() throws Exception {
        mockMvc.perform(avecFormulaireValide(post(LISTE))
                        .param("entrepriseId", "2")
                        .param("entreprise", "2")
                        .with(compte(ATLAS)).with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(offres.findAll()).filteredOn(o -> TITRE_CREE.equals(o.getTitre()))
                .singleElement()
                .satisfies(o -> assertThat(o.getEntreprise().getNom()).isEqualTo("Atlas Logiciel"));
    }

    static Stream<Arguments> champsInvalides() {
        return Stream.of(
                Arguments.of("titre", ""),
                Arguments.of("titre", "x".repeat(151)),
                Arguments.of("description", "x".repeat(4001)),
                Arguments.of("lieu", "x".repeat(101)),
                Arguments.of("dureeSemaines", "0"),
                Arguments.of("nombrePostes", "0"),
                Arguments.of("idFiliere", ""));
    }

    // T-US02-23 — CA-1, Q-15, Q-16
    @ParameterizedTest(name = "{0} = {1}")
    @MethodSource("champsInvalides")
    void reafficheLeFormulaireInvalide(String champ, String valeur) throws Exception {
        long avant = offres.count();

        mockMvc.perform(avecFormulaireValideSauf(post(LISTE), champ, valeur)
                        .with(compte(ATLAS)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("offre", champ));

        assertThat(offres.count()).isEqualTo(avant);
    }

    // T-US02-24 — CA-1
    @Test
    void modifieUnBrouillonParLeFormulaire() throws Exception {
        mockMvc.perform(get(DETAIL + O1_BROUILLON_ATLAS + "/modifier").with(compte(ATLAS)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Refonte")));

        mockMvc.perform(avecFormulaireValide(post(DETAIL + O1_BROUILLON_ATLAS + "/modifier"))
                        .with(compte(ATLAS)).with(csrf()))
                .andExpect(status().is3xxRedirection());

        Offre o1 = offre(O1_BROUILLON_ATLAS);
        assertThat(o1.getTitre()).isEqualTo(TITRE_CREE);
        assertThat(o1.getLieu()).isEqualTo("Rabat");
        assertThat(o1.getStatut()).isEqualTo(StatutOffre.BROUILLON);
    }

    // T-US02-25 — CA-2
    @Test
    void soumetParPostEtAfficheLeNouveauStatut() throws Exception {
        mockMvc.perform(post(DETAIL + O1_BROUILLON_ATLAS + "/soumettre").with(compte(ATLAS)).with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(offre(O1_BROUILLON_ATLAS).getStatut()).isEqualTo(StatutOffre.SOUMISE);
        mockMvc.perform(get(DETAIL + O1_BROUILLON_ATLAS).with(compte(ATLAS)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsStringIgnoringCase("soumise")));
    }

    // T-US02-26 — CA-2, CA-3
    @Test
    void masqueLesActionsHorsBrouillon() throws Exception {
        mockMvc.perform(get(DETAIL + O2_SOUMISE_ATLAS).with(compte(ATLAS)))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(DETAIL + O2_SOUMISE_ATLAS + "/soumettre"))))
                .andExpect(content().string(not(containsString(DETAIL + O2_SOUMISE_ATLAS + "/modifier"))));

        mockMvc.perform(get(DETAIL + O1_BROUILLON_ATLAS).with(compte(ATLAS)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(DETAIL + O1_BROUILLON_ATLAS + "/soumettre")))
                .andExpect(content().string(containsString(DETAIL + O1_BROUILLON_ATLAS + "/modifier")));
    }

    // T-US02-27 — CA-3
    @Test
    void afficheUnMessageSiModificationHorsBrouillon() throws Exception {
        String titre = offre(O2_SOUMISE_ATLAS).getTitre();

        mockMvc.perform(avecFormulaireValide(post(DETAIL + O2_SOUMISE_ATLAS + "/modifier"))
                        .with(compte(ATLAS)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("erreur"));

        assertThat(offre(O2_SOUMISE_ATLAS).getTitre()).isEqualTo(titre);
    }

    // T-US02-28 — CA-3
    @Test
    void afficheUnMessageSiSoumissionHorsBrouillon() throws Exception {
        long avant = historiques.count();

        mockMvc.perform(post(DETAIL + O2_SOUMISE_ATLAS + "/soumettre").with(compte(ATLAS)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("erreur"));

        assertThat(offre(O2_SOUMISE_ATLAS).getStatut()).isEqualTo(StatutOffre.SOUMISE);
        assertThat(historiques.count()).isEqualTo(avant);
    }

    // T-US02-29 — CA-3, EF-02
    @ParameterizedTest
    @CsvSource({
            "GET, /tuteur/offres/1",
            "GET, /tuteur/offres/1/modifier",
            "POST, /tuteur/offres/1/modifier",
            "POST, /tuteur/offres/1/soumettre"
    })
    void refuseUneAutreEntreprise(String methode, String url) throws Exception {
        String titre = offre(O1_BROUILLON_ATLAS).getTitre();
        MockHttpServletRequestBuilder requete = methode.equals("GET")
                ? get(url)
                : avecFormulaireValide(post(url)).with(csrf());

        mockMvc.perform(requete.with(compte(RIF)))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/acces-refuse"))
                .andExpect(content().string(not(containsString("Refonte"))));

        assertThat(offre(O1_BROUILLON_ATLAS).getTitre()).isEqualTo(titre);
        assertThat(offre(O1_BROUILLON_ATLAS).getStatut()).isEqualTo(StatutOffre.BROUILLON);
    }

    // T-US02-30 — EF-02, US-01 CA-3
    @ParameterizedTest
    @CsvSource({
            "etu.gi1, GET, /tuteur/offres",
            "etu.gi1, GET, /tuteur/offres/nouvelle",
            "etu.gi1, POST, /tuteur/offres",
            "etu.gi1, POST, /tuteur/offres/1/soumettre",
            "resp.gi, GET, /tuteur/offres",
            "resp.gi, GET, /tuteur/offres/nouvelle",
            "resp.gi, POST, /tuteur/offres",
            "resp.gi, POST, /tuteur/offres/1/soumettre"
    })
    void refuseUnAutreRole(String identifiant, String methode, String url) throws Exception {
        long avant = offres.count();
        MockHttpServletRequestBuilder requete = methode.equals("GET")
                ? get(url)
                : avecFormulaireValide(post(url)).with(csrf());

        mockMvc.perform(requete.with(compte(identifiant)))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/acces-refuse"));

        assertThat(offres.count()).isEqualTo(avant);
        assertThat(offre(O1_BROUILLON_ATLAS).getStatut()).isEqualTo(StatutOffre.BROUILLON);
    }

    // T-US02-31 — EF-02
    @ParameterizedTest
    @CsvSource({
            "GET, /tuteur/offres",
            "GET, /tuteur/offres/1",
            "GET, /tuteur/offres/1/modifier",
            "POST, /tuteur/offres/1/soumettre"
    })
    void redirigeUnVisiteurVersLaConnexion(String methode, String url) throws Exception {
        MockHttpServletRequestBuilder requete = methode.equals("GET") ? get(url) : post(url).with(csrf());

        mockMvc.perform(requete)
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/connexion"))
                .andExpect(content().string(""));

        assertThat(offre(O1_BROUILLON_ATLAS).getStatut()).isEqualTo(StatutOffre.BROUILLON);
    }

    // T-US02-32 — ENF-01
    @Test
    void refuseUnPostSansJeton() throws Exception {
        mockMvc.perform(post(DETAIL + O1_BROUILLON_ATLAS + "/soumettre").with(compte(ATLAS)))
                .andExpect(status().isForbidden());

        assertThat(offre(O1_BROUILLON_ATLAS).getStatut()).isEqualTo(StatutOffre.BROUILLON);
    }

    // T-US02-33 — plan.md (offre inexistante)
    @Test
    void afficheUn404SiOffreInexistante() throws Exception {
        mockMvc.perform(get(DETAIL + 999_999).with(compte(ATLAS)))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("La page demandée")))
                .andExpect(content().string(not(containsString("OffreIntrouvableException"))));
    }

    // T-US02-34 — plan.md
    @Test
    void afficheLeLienMesOffresSurLAccueil() throws Exception {
        mockMvc.perform(get("/tuteur/accueil").with(compte(ATLAS)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(LISTE)));
    }
}
