package ma.ensa.stageflow.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.Map;
import ma.ensa.stageflow.application.TableauDeBord;
import ma.ensa.stageflow.domaine.StatutOffre;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

class TableauDeBordControllerTest extends BaseTableauDeBordTest {

    // T-US08-18 — CA-1, CA-2
    @Test
    void afficheLeTableauDeBordDeSaFiliere() throws Exception {
        MvcResult resultat = mockMvc.perform(get(TABLEAU, GI).with(compte("resp.gi")))
                .andExpect(status().isOk())
                .andExpect(view().name("responsable/tableau-de-bord"))
                .andExpect(content().string(containsString("33,3 %")))
                .andReturn();

        TableauDeBord tableau = (TableauDeBord) resultat.getModelAndView().getModel().get("tableau");
        assertThat(tableau.offresParStatut()).containsAllEntriesOf(Map.of(
                StatutOffre.BROUILLON, 1L,
                StatutOffre.SOUMISE, 1L,
                StatutOffre.PUBLIEE, 6L,
                StatutOffre.POURVUE, 1L));
        assertThat(tableau.totalCandidatures()).isEqualTo(8L);
    }

    // T-US08-19 — CA-2
    @Test
    void afficheZeroVirguleZeroPourcentSansPlacement() throws Exception {
        mockMvc.perform(get(TABLEAU, GIND).with(compte("resp.gind")))
                .andExpect(status().isOk())
                .andExpect(view().name("responsable/tableau-de-bord"))
                .andExpect(content().string(containsString("0,0 %")));
    }

    // T-US08-20 — E9
    @Test
    void redirigeVersLaFiliereDuResponsable() throws Exception {
        mockMvc.perform(get(RACCOURCI).with(compte("resp.gi")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/responsable/filieres/1/tableau-de-bord"));
        mockMvc.perform(get(RACCOURCI).with(compte("resp.gind")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/responsable/filieres/2/tableau-de-bord"));
    }

    // T-US08-21 — E7
    @Test
    void repond404PourUneFiliereInexistante() throws Exception {
        mockMvc.perform(get(TABLEAU, INCONNUE).with(compte("resp.gi")))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"));
    }

    // T-US08-25 — E10
    @Test
    void accueilContientLeLien() throws Exception {
        mockMvc.perform(get(ACCUEIL).with(compte("resp.gi")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/responsable/tableau-de-bord\"")));
    }
}
