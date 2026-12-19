package com.stageflow.web;

import com.stageflow.config.UtilisateurDetailsService;
import com.stageflow.domain.Offre;
import com.stageflow.repository.OffreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecuriteWebTest {
    @Autowired MockMvc mvc;
    @Autowired UtilisateurDetailsService details;
    @Autowired OffreRepository offres;

    RequestPostProcessor connecte(String identifiant) {
        return user(details.loadUserByUsername(identifiant));
    }

    Long offreId(String titre) {
        return offres.findAll().stream().filter(o -> o.getTitre().equals(titre)).map(Offre::getId).findFirst().orElseThrow();
    }

    @Test
    void pageProtegeeRedirigeVersLogin() throws Exception {
        mvc.perform(get("/etudiant/offres")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get("/")).andExpect(status().is3xxRedirection());
    }

    @Test
    void pageDeLoginAccessible() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Mot de passe")));
    }

    @Test
    void accueilRedirigeSelonLeRole() throws Exception {
        mvc.perform(get("/").with(connecte("lea.martin"))).andExpect(redirectedUrl("/etudiant/offres"));
        mvc.perform(get("/").with(connecte("tuteur.altea"))).andExpect(redirectedUrl("/tuteur/offres"));
        mvc.perform(get("/").with(connecte("resp.info"))).andExpect(redirectedUrl("/responsable/dashboard"));
    }

    @Test
    void cloisonnementParRole() throws Exception {
        mvc.perform(get("/tuteur/offres").with(connecte("lea.martin"))).andExpect(status().isForbidden());
        mvc.perform(get("/responsable/dashboard").with(connecte("lea.martin"))).andExpect(status().isForbidden());
        mvc.perform(get("/etudiant/offres").with(connecte("tuteur.altea"))).andExpect(status().isForbidden());
        mvc.perform(get("/responsable/offres").with(connecte("tuteur.altea"))).andExpect(status().isForbidden());
        mvc.perform(get("/tuteur/offres/nouvelle").with(connecte("resp.info"))).andExpect(status().isForbidden());
    }

    @Test
    void lesPagesDeChaqueRoleSAffichent() throws Exception {
        mvc.perform(get("/etudiant/offres").with(connecte("lea.martin"))).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Développeur web junior")));
        mvc.perform(get("/etudiant/offres?q=zzz").with(connecte("lea.martin"))).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Aucune offre")));
        mvc.perform(get("/etudiant/candidatures").with(connecte("lea.martin"))).andExpect(status().isOk());
        mvc.perform(get("/tuteur/offres").with(connecte("tuteur.altea"))).andExpect(status().isOk());
        mvc.perform(get("/tuteur/offres/nouvelle").with(connecte("tuteur.altea"))).andExpect(status().isOk());
        mvc.perform(get("/responsable/dashboard").with(connecte("resp.info"))).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Taux de placement")));
        mvc.perform(get("/responsable/offres").with(connecte("resp.info"))).andExpect(status().isOk());
    }

    @Test
    void etudiantNeVoitPasUneOffreDUneAutreFiliere() throws Exception {
        mvc.perform(get("/etudiant/offres/" + offreId("Assistant contrôle de gestion")).with(connecte("lea.martin")))
                .andExpect(status().isForbidden());
    }

    @Test
    void etudiantNeVoitPasUnBrouillon() throws Exception {
        mvc.perform(get("/etudiant/offres/" + offreId("Testeur logiciel (brouillon)")).with(connecte("lea.martin")))
                .andExpect(status().isForbidden());
    }

    @Test
    void tuteurNAccedePasAuxOffresDUneAutreEntreprise() throws Exception {
        Long devops = offreId("Assistant DevOps");
        mvc.perform(get("/tuteur/offres/" + devops).with(connecte("tuteur.altea"))).andExpect(status().isForbidden());
        mvc.perform(get("/tuteur/offres/" + devops + "/modifier").with(connecte("tuteur.altea"))).andExpect(status().isForbidden());
        mvc.perform(post("/tuteur/offres/" + devops + "/soumettre").with(connecte("tuteur.altea")).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void responsableNePublieQueSaFiliere() throws Exception {
        Long gestion = offreId("Assistant contrôle de gestion");
        mvc.perform(post("/responsable/offres/" + gestion + "/publier").with(connecte("resp.info")).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/responsable/offres/" + gestion).with(connecte("resp.info"))).andExpect(status().isForbidden());
    }

    @Test
    void postSansCsrfRefuse() throws Exception {
        mvc.perform(post("/etudiant/candidatures/1/retirer").with(connecte("lea.martin"))).andExpect(status().isForbidden());
    }

    @Test
    void ressourceInexistante() throws Exception {
        mvc.perform(get("/tuteur/offres/987654").with(connecte("tuteur.altea"))).andExpect(status().isNotFound());
    }

    @Test
    void regleMetierAfficheUnMessage() throws Exception {
        // un tuteur ne peut pas soumettre deux fois une offre déjà publiée
        Long dev = offreId("Développeur web junior");
        mvc.perform(post("/tuteur/offres/" + dev + "/soumettre").with(connecte("tuteur.altea")).with(csrf())
                        .header("Referer", "http://localhost/tuteur/offres/" + dev))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tuteur/offres/" + dev))
                .andExpect(flash().attributeExists("erreur"));
    }

    @Test
    void validationDuFormulaireOffre() throws Exception {
        mvc.perform(post("/tuteur/offres").with(connecte("tuteur.altea")).with(csrf())
                        .param("titre", "").param("description", "d").param("lieu", "L")
                        .param("filiereId", "1").param("dureeSemaines", "0").param("nombrePostes", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Le titre est obligatoire.")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("au moins 1 semaine")));
    }
}
