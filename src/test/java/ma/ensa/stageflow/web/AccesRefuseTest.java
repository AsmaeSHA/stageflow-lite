package ma.ensa.stageflow.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
class AccesRefuseTest {

    @Autowired
    private MockMvc mockMvc;

    // T-US01-37 — CA-3
    @Test
    void repond403AvecUnRefusExpliciteEnGetCommeEnPost() throws Exception {
        verifierLeRefus(get("/acces-refuse"));
        verifierLeRefus(post("/acces-refuse").with(csrf()));
    }

    private void verifierLeRefus(MockHttpServletRequestBuilder requete) throws Exception {
        mockMvc.perform(requete)
                .andExpect(status().isForbidden())
                .andExpect(content().string(containsString("Accès refusé")));
    }
}
