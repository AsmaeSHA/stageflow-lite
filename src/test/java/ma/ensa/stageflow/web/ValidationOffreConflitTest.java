package ma.ensa.stageflow.web;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import ma.ensa.stageflow.application.ServiceValidationOffre;
import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

class ValidationOffreConflitTest extends BaseValidationOffreTest {

    @MockitoBean
    private ServiceValidationOffre service;

    // T-US03-27 — plan.md §5
    @Test
    void signaleUneModificationSimultanee() throws Exception {
        OptimisticLockingFailureException conflit = new OptimisticLockingFailureException("conflit de version");
        doThrow(conflit).when(service).publier(O2_SOUMISE, "resp.gi");
        doThrow(conflit).when(service).refuser(O2_SOUMISE, "Motif", "resp.gi");

        mockMvc.perform(post(PUBLICATION, O2_SOUMISE).with(compte("resp.gi")).with(csrf()))
                .andExpect(redirectedUrl(LISTE + "/2"))
                .andExpect(flash().attribute("erreur", containsString("modifiée entre-temps")));
        mockMvc.perform(post(REFUS, O2_SOUMISE).param("motif", "Motif").with(compte("resp.gi")).with(csrf()))
                .andExpect(redirectedUrl(LISTE + "/2"))
                .andExpect(flash().attribute("erreur", containsString("modifiée entre-temps")));
    }
}
