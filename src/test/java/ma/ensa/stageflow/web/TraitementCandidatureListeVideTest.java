package ma.ensa.stageflow.web;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import ma.ensa.stageflow.application.ServiceTraitementCandidature;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

class TraitementCandidatureListeVideTest extends BaseTraitementCandidatureTest {

    @MockitoBean
    private ServiceTraitementCandidature service;

    // T-US06-21 — P1
    @Test
    void signaleUneListeVide() throws Exception {
        when(service.lister("tuteur.atlas")).thenReturn(List.of());

        mockMvc.perform(get(LISTE).with(compte("tuteur.atlas")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aucune candidature reçue")));
    }
}
