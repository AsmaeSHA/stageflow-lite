package ma.ensa.stageflow.web;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import ma.ensa.stageflow.application.ServiceCandidature;
import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

class DecisionConflitTest extends BaseCandidatureTest {

    @MockitoBean
    private ServiceCandidature service;

    // T-US07-34 — Q-19
    @Test
    void signaleUnConflitDeVersion() throws Exception {
        OptimisticLockingFailureException conflit = new OptimisticLockingFailureException("conflit de version");
        doThrow(conflit).when(service).accepter(3L, "etu.gi2");

        mockMvc.perform(post("/etudiant/candidatures/{id}/acceptation", 3).with(compte("etu.gi2")).with(csrf()))
                .andExpect(redirectedUrl("/etudiant/candidatures/3"))
                .andExpect(flash().attribute("erreur", containsString("modifiée entre-temps")));
    }
}
