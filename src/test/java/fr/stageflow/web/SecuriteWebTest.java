package fr.stageflow.web;

import fr.stageflow.Fixtures;
import fr.stageflow.domain.*;
import fr.stageflow.service.CandidatureService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Vérifie que les droits sont contrôlés côté serveur sur chaque requête (EF-02, ENF-01). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecuriteWebTest {
    @Autowired MockMvc mvc;
    @Autowired Fixtures fx;
    @Autowired CandidatureService candidatures;

    Offre offre;
    Candidature candidature;

    @BeforeEach
    void setUp() {
        fx.creer();
        offre = fx.offrePubliee(fx.tutAcme, fx.respInfo, "Offre Info", fx.info, 1);
        candidature = candidatures.candidater(fx.etu1, offre.getId(), "ma lettre");
    }

    @Test
    void anonymeRedirigeVersConnexion() throws Exception {
        mvc.perform(get("/etudiant/offres")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/connexion"));
        mvc.perform(get("/tuteur/offres")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/responsable/tableau-de-bord")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/connexion")).andExpect(status().isOk());
    }

    @Test
    void chaqueRoleNAccedeQuASesPages() throws Exception {
        mvc.perform(get("/etudiant/offres").with(user("etu1").roles("ETUDIANT"))).andExpect(status().isOk());
        mvc.perform(get("/tuteur/offres").with(user("etu1").roles("ETUDIANT"))).andExpect(status().isForbidden());
        mvc.perform(get("/responsable/offres").with(user("etu1").roles("ETUDIANT"))).andExpect(status().isForbidden());
        mvc.perform(get("/etudiant/offres").with(user("tut-acme").roles("TUTEUR"))).andExpect(status().isForbidden());
        mvc.perform(get("/responsable/tableau-de-bord").with(user("tut-acme").roles("TUTEUR")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/tuteur/offres/nouvelle").with(user("resp-info").roles("RESPONSABLE")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/responsable/tableau-de-bord").with(user("resp-info").roles("RESPONSABLE")))
                .andExpect(status().isOk());
    }

    @Test
    void etudiantNeVoitPasLaCandidatureDUnAutre() throws Exception {
        mvc.perform(get("/etudiant/candidatures/" + candidature.getId()).with(user("etu1").roles("ETUDIANT")))
                .andExpect(status().isOk());
        mvc.perform(get("/etudiant/candidatures/" + candidature.getId()).with(user("etu2").roles("ETUDIANT")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/etudiant/candidatures/" + candidature.getId() + "/retirer").with(csrf())
                .with(user("etu2").roles("ETUDIANT"))).andExpect(status().isForbidden());
    }

    @Test
    void etudiantNeVoitPasLesOffresDUneAutreFiliere() throws Exception {
        mvc.perform(get("/etudiant/offres/" + offre.getId()).with(user("etu3").roles("ETUDIANT")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/etudiant/offres/" + offre.getId() + "/candidater").with(csrf()).param("lettre", "x")
                .with(user("etu3").roles("ETUDIANT"))).andExpect(status().isForbidden());
    }

    @Test
    void tuteurLimiteASonEntreprise() throws Exception {
        mvc.perform(get("/tuteur/offres/" + offre.getId()).with(user("tut-acme").roles("TUTEUR")))
                .andExpect(status().isOk());
        mvc.perform(get("/tuteur/offres/" + offre.getId()).with(user("tut-globex").roles("TUTEUR")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/tuteur/candidatures/" + candidature.getId()).with(user("tut-globex").roles("TUTEUR")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/tuteur/candidatures/" + candidature.getId() + "/traiter").with(csrf())
                .param("statut", "EN_ETUDE").with(user("tut-globex").roles("TUTEUR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void responsableLimiteASaFiliere() throws Exception {
        mvc.perform(get("/responsable/offres/" + offre.getId()).with(user("resp-info").roles("RESPONSABLE")))
                .andExpect(status().isOk());
        mvc.perform(get("/responsable/offres/" + offre.getId()).with(user("resp-gestion").roles("RESPONSABLE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void ressourceInexistante() throws Exception {
        mvc.perform(get("/tuteur/offres/99999").with(user("tut-acme").roles("TUTEUR")))
                .andExpect(status().isNotFound());
    }

    @Test
    void postSansCsrfRefuse() throws Exception {
        mvc.perform(post("/etudiant/candidatures/" + candidature.getId() + "/retirer")
                .with(user("etu1").roles("ETUDIANT"))).andExpect(status().isForbidden());
    }

    @Test
    void regleMetierAfficheUneErreurSansPlanter() throws Exception {
        // etu1 a déjà candidaté à cette offre
        mvc.perform(post("/etudiant/offres/" + offre.getId() + "/candidater").with(csrf()).param("lettre", "x")
                .header("Referer", "http://localhost/etudiant/offres/" + offre.getId())
                .with(user("etu1").roles("ETUDIANT")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiant/offres/" + offre.getId()))
                .andExpect(flash().attributeExists("erreur"));
    }

    @Test
    void formulaireOffreInvalide() throws Exception {
        mvc.perform(post("/tuteur/offres").with(csrf()).with(user("tut-acme").roles("TUTEUR"))
                .param("titre", "").param("dureeSemaines", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("tuteur/offre-form"))
                .andExpect(model().attributeHasFieldErrors("offreForm", "titre", "description", "filiereId",
                        "dureeSemaines", "lieu", "nombrePostes"));
    }

    @Test
    void creationOffreParTuteur() throws Exception {
        mvc.perform(post("/tuteur/offres").with(csrf()).with(user("tut-acme").roles("TUTEUR"))
                .param("titre", "Nouvelle").param("description", "d").param("filiereId", fx.info.getId().toString())
                .param("dureeSemaines", "10").param("lieu", "Lille").param("nombrePostes", "2"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void pagesEnFrancais() throws Exception {
        mvc.perform(get("/etudiant/offres").with(user("etu1").roles("ETUDIANT")))
                .andExpect(content().string(containsString("lang=\"fr\"")))
                .andExpect(content().string(containsString("Offre Info")));
        mvc.perform(get("/tuteur/offres/" + offre.getId()).with(user("tut-acme").roles("TUTEUR")))
                .andExpect(content().string(containsString("Candidatures reçues")));
        mvc.perform(get("/responsable/tableau-de-bord").with(user("resp-info").roles("RESPONSABLE")))
                .andExpect(content().string(containsString("Taux de placement")));
    }
}
