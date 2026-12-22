package ma.ensa.stageflow.web;

import static ma.ensa.stageflow.HorlogeFigee.J;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import ma.ensa.stageflow.HorlogeFigee;
import ma.ensa.stageflow.FabriqueOffres;
import ma.ensa.stageflow.persistance.EntrepriseRepository;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.ResultActions;

/** Offre dont la date limite est dépassée, dans l'interface de l'étudiant (US-09). */
@Import(HorlogeFigee.class)
class CandidatureDateLimiteTest extends BaseCandidatureTest {

    private static final String GI3 = "etu.gi3";
    private static final String MESSAGE = "La date limite de candidature est dépassée";

    @Autowired
    private OffreRepository offres;
    @Autowired
    private FiliereRepository filieres;
    @Autowired
    private EntrepriseRepository entreprises;

    private long idExpiree;

    @BeforeEach
    void preparer() {
        FabriqueOffres fabriqueOffres = new FabriqueOffres(offres, filieres, entreprises);
        idExpiree = fabriqueOffres.publiee("Stage zébulon expiré", "Rabat", J.minusDays(1)).getId();
        fabriqueOffres.publiee("Stage zébulon ouvert", "Rabat", J);
    }

    private static void verifierRefusAvecMessage(ResultActions resultat) throws Exception {
        resultat.andExpect(status().isForbidden())
                .andExpect(view().name("acces-refuse"))
                .andExpect(model().attribute("message", MESSAGE))
                .andExpect(content().string(containsString(MESSAGE)));
    }

    // T-US09-19 — CA-2
    @Test
    void nAffichePasLOffreExpireeDansLaListe() throws Exception {
        mockMvc.perform(get(LISTE).with(compte(GI3)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Stage zébulon ouvert")))
                .andExpect(content().string(not(containsString("Stage zébulon expiré"))));
    }

    // T-US09-20 — CA-2
    @Test
    void refuseLeDetailAvecLeMessage() throws Exception {
        verifierRefusAvecMessage(mockMvc.perform(get(DETAIL, idExpiree).with(compte(GI3))));
    }

    // T-US09-21 — CA-3
    @ParameterizedTest
    @ValueSource(strings = {LETTRE, ""})
    void refuseLEnvoiApresLaDateSansRienEcrire(String lettre) throws Exception {
        long candidaturesAvant = nombreDeCandidatures();
        long historiquesAvant = nombreDEntreesDHistorique();

        verifierRefusAvecMessage(mockMvc.perform(envoi(idExpiree, GI3, lettre)));

        assertThat(nombreDeCandidatures()).isEqualTo(candidaturesAvant);
        assertThat(nombreDEntreesDHistorique()).isEqualTo(historiquesAvant);
    }

    // T-US09-22 — EF-02
    @Test
    void neDonnePasLeMessageAUneAutreFiliere() throws Exception {
        mockMvc.perform(get(DETAIL, idExpiree).with(compte("etu.gind1")))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/acces-refuse"))
                .andExpect(resultat -> assertThat(resultat.getModelAndView()).isNull());
        mockMvc.perform(envoi(idExpiree, "etu.gind1", LETTRE))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/acces-refuse"));
    }

    // T-US09-23 — EF-02
    @ParameterizedTest
    @ValueSource(strings = {"tuteur.atlas", "resp.gi"})
    void refuseLesAutresRoles(String identifiant) throws Exception {
        mockMvc.perform(get(DETAIL, idExpiree).with(compte(identifiant)).with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(envoi(idExpiree, identifiant, LETTRE))
                .andExpect(status().isForbidden());
    }
}
