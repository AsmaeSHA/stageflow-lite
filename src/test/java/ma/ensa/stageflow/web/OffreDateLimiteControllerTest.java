package ma.ensa.stageflow.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import ma.ensa.stageflow.HorlogeFigee;
import ma.ensa.stageflow.FabriqueOffres;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.persistance.EntrepriseRepository;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

/** Saisie de la date limite dans l'interface du tuteur (US-09). */
@SpringBootTest
@AutoConfigureMockMvc
@Import(HorlogeFigee.class)
@Transactional
class OffreDateLimiteControllerTest {

    private static final String LISTE = "/tuteur/offres";
    private static final String DETAIL = "/tuteur/offres/{id}";
    private static final String MODIFICATION = "/tuteur/offres/{id}/modifier";
    private static final String ATLAS = "tuteur.atlas";
    private static final String TITRE = "Offre datée par le test";
    private static final LocalDate DATE = LocalDate.of(2030, 1, 31);

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserDetailsService comptes;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private FiliereRepository filieres;
    @Autowired
    private EntrepriseRepository entreprises;

    private RequestPostProcessor compte(String identifiant) {
        return user(comptes.loadUserByUsername(identifiant));
    }

    private Offre brouillonDate() {
        return new FabriqueOffres(offres, filieres, entreprises).brouillon(TITRE, "Rabat", DATE);
    }

    private MockHttpServletRequestBuilder formulaire(MockHttpServletRequestBuilder requete, String date) {
        String idGi = filieres.findAll().stream()
                .filter(f -> f.getCode().equals("GI"))
                .findFirst().orElseThrow().getId().toString();
        return requete.param("titre", TITRE)
                .param("description", "Description de l'offre")
                .param("idFiliere", idGi)
                .param("dureeSemaines", "12")
                .param("lieu", "Rabat")
                .param("nombrePostes", "2")
                .param("dateLimiteCandidature", date);
    }

    private long nombreDOffresDuTest() {
        return offres.findAll().stream().filter(o -> TITRE.equals(o.getTitre())).count();
    }

    // T-US09-15 — CA-1
    @Test
    void enregistreEtAfficheLaDateSaisie() throws Exception {
        mockMvc.perform(formulaire(post(LISTE), "2030-01-31").with(compte(ATLAS)).with(csrf()))
                .andExpect(status().is3xxRedirection());

        Offre creee = offres.findAll().stream()
                .filter(o -> TITRE.equals(o.getTitre()))
                .findFirst().orElseThrow();
        assertThat(creee.getDateLimiteCandidature()).isEqualTo(DATE);
        mockMvc.perform(get(DETAIL, creee.getId()).with(compte(ATLAS)))
                .andExpect(content().string(containsString("31/01/2030")));
    }

    // T-US09-16 — CA-1
    @Test
    void preremplitLeFormulaireDeModificationAvecLaDate() throws Exception {
        mockMvc.perform(get(MODIFICATION, brouillonDate().getId()).with(compte(ATLAS)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"2030-01-31\"")));
    }

    // T-US09-17 — CA-1
    @Test
    void reafficheLeFormulaireSiLaDateEstIllisible() throws Exception {
        mockMvc.perform(formulaire(post(LISTE), "31-13-abc").with(compte(ATLAS)).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("tuteur/offre-form"))
                .andExpect(model().attributeHasFieldErrors("offre", "dateLimiteCandidature"))
                .andExpect(content().string(containsString("date valide")));

        assertThat(nombreDOffresDuTest()).isZero();
    }

    // T-US09-18 — CA-1, EF-02
    @ParameterizedTest
    @ValueSource(strings = {"etu.gi1", "resp.gi", "tuteur.rif"})
    void refuseLEnvoiDUneDateParUnAutre(String identifiant) throws Exception {
        Offre offre = brouillonDate();

        mockMvc.perform(formulaire(post(MODIFICATION, offre.getId()), "2031-01-01")
                        .with(compte(identifiant)).with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(offre.getDateLimiteCandidature()).isEqualTo(DATE);
    }
}
