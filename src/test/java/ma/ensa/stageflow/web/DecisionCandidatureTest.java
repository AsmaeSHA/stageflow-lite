package ma.ensa.stageflow.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.persistance.OffreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

class DecisionCandidatureTest extends BaseCandidatureTest {

    private static final String FICHE = "/etudiant/candidatures/{id}";
    private static final String ACCEPTATION = "/etudiant/candidatures/{id}/acceptation";
    private static final String RETRAIT = "/etudiant/candidatures/{id}/retrait";

    private static final String BOUTON_ACCEPTER = ">Accepter</button>";
    private static final String BOUTON_RETIRER = ">Retirer</button>";
    private static final String AVERTISSEMENT = "retire vos autres candidatures actives";
    private static final String GI2 = "etu.gi2";

    @Autowired
    private OffreRepository offres;

    // T-US07-21 — CA-5
    @Test
    void lieChaqueCandidatureASaPage() throws Exception {
        mockMvc.perform(get(MES_CANDIDATURES).with(compte(GI2)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/etudiant/candidatures/3\"")))
                .andExpect(content().string(containsString("href=\"/etudiant/candidatures/4\"")))
                .andExpect(content().string(containsString(">Consulter</a>")));
    }

    // T-US07-22 — CA-1, CA-4
    @Test
    void proposeLAccepterSurUneRetenue() throws Exception {
        mockMvc.perform(get(FICHE, 3).with(compte(GI2)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("API de gestion de stock")))
                .andExpect(content().string(containsString("retenue")))
                .andExpect(content().string(containsString(BOUTON_ACCEPTER)))
                .andExpect(content().string(containsString(AVERTISSEMENT)))
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andExpect(content().string(not(containsString(BOUTON_RETIRER))));
    }

    // T-US07-23 — CA-4
    @Test
    void proposeLeRetraitSurUneSoumiseOuEnEtude() throws Exception {
        for (long id : List.of(4L, 9L)) {
            mockMvc.perform(get(FICHE, id).with(compte(GI2)))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString(BOUTON_RETIRER)))
                    .andExpect(content().string(not(containsString(BOUTON_ACCEPTER))));
        }
    }

    // T-US07-24 — CA-4
    @Test
    void neProposeAucuneActionSurUnEtatFinal() throws Exception {
        verifierSansAction(1L, "etu.gi1", "acceptée");
        verifierSansAction(2L, "etu.gi1", "retirée");
        verifierSansAction(6L, "etu.gi3", "refusée");
    }

    // T-US07-25 — CA-1
    @Test
    void confirmeLAcceptation() throws Exception {
        mockMvc.perform(action(ACCEPTATION, 3, GI2).with(csrf()))
                .andExpect(redirectedUrl(MES_CANDIDATURES))
                .andExpect(flash().attribute("confirmation", "Candidature acceptée."));

        assertThat(statut(3L)).isEqualTo(StatutCandidature.ACCEPTEE);
    }

    // T-US07-26 — CA-4
    @Test
    void confirmeLeRetrait() throws Exception {
        mockMvc.perform(action(RETRAIT, 4, GI2).with(csrf()))
                .andExpect(redirectedUrl(MES_CANDIDATURES))
                .andExpect(flash().attribute("confirmation", "Candidature retirée."));

        assertThat(statut(4L)).isEqualTo(StatutCandidature.RETIREE);
    }

    // T-US07-27 — CA-3
    @Test
    void afficheLeRefusSansPoste() throws Exception {
        Offre offre = offres.findById(O3_PUBLIEE).orElseThrow();
        ReflectionTestUtils.setField(offre, "postesAttribues", 2);
        ReflectionTestUtils.setField(offre, "statut", StatutOffre.POURVUE);

        mockMvc.perform(action(ACCEPTATION, 3, GI2).with(csrf()))
                .andExpect(redirectedUrl("/etudiant/candidatures/3"))
                .andExpect(flash().attribute("erreur", "Cette offre n'a plus de poste disponible."));

        assertThat(statut(3L)).isEqualTo(StatutCandidature.RETENUE);
    }

    // T-US07-28 — CA-4, CA-5
    @Test
    void afficheLeRefusDUneActionInterdite() throws Exception {
        mockMvc.perform(action(ACCEPTATION, 4, GI2).with(csrf()))
                .andExpect(redirectedUrl("/etudiant/candidatures/4"))
                .andExpect(flash().attribute("erreur", "Seule une candidature retenue peut être acceptée."));
        mockMvc.perform(action(RETRAIT, 3, GI2).with(csrf()))
                .andExpect(redirectedUrl("/etudiant/candidatures/3"))
                .andExpect(flash().attribute("erreur", "Cette candidature ne peut pas être retirée."));

        assertThat(statut(4L)).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(statut(3L)).isEqualTo(StatutCandidature.RETENUE);
    }

    // T-US07-29 — CA-5
    @Test
    void refuseUnAutreEtudiant() throws Exception {
        verifierRefusDAcces("etu.gi3");
    }

    // T-US07-30 — CA-5, EF-02
    @Test
    void refuseTuteurEtResponsable() throws Exception {
        verifierRefusDAcces("tuteur.atlas");
        verifierRefusDAcces("resp.gi");
    }

    // T-US07-31 — ENF-01
    @Test
    void redirigeUnVisiteur() throws Exception {
        for (MockHttpServletRequestBuilder requete : List.of(get(FICHE, 3),
                post(ACCEPTATION, 3).with(csrf()), post(RETRAIT, 4).with(csrf()))) {
            mockMvc.perform(requete)
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/connexion"));
        }
        assertThat(statut(3L)).isEqualTo(StatutCandidature.RETENUE);
        assertThat(statut(4L)).isEqualTo(StatutCandidature.SOUMISE);
    }

    // T-US07-32 — ENF-01
    @Test
    void refuseSansJetonCsrf() throws Exception {
        mockMvc.perform(action(ACCEPTATION, 3, GI2)).andExpect(status().isForbidden());
        mockMvc.perform(action(RETRAIT, 4, GI2)).andExpect(status().isForbidden());

        assertThat(statut(3L)).isEqualTo(StatutCandidature.RETENUE);
        assertThat(statut(4L)).isEqualTo(StatutCandidature.SOUMISE);
    }

    // T-US07-33 — plan.md §4
    @Test
    void repond404PourUneCandidatureInexistante() throws Exception {
        mockMvc.perform(get(FICHE, 999_999).with(compte(GI2))).andExpect(status().isNotFound());
        mockMvc.perform(action(ACCEPTATION, 999_999, GI2).with(csrf())).andExpect(status().isNotFound());
        mockMvc.perform(action(RETRAIT, 999_999, GI2).with(csrf())).andExpect(status().isNotFound());
    }

    private MockHttpServletRequestBuilder action(String route, long id, String identifiant) {
        return post(route, id).with(compte(identifiant));
    }

    private StatutCandidature statut(long id) {
        return candidatures.findById(id).orElseThrow().getStatut();
    }

    private void verifierSansAction(long id, String identifiant, String libelle) throws Exception {
        mockMvc.perform(get(FICHE, id).with(compte(identifiant)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(libelle)))
                .andExpect(content().string(not(containsString(BOUTON_ACCEPTER))))
                .andExpect(content().string(not(containsString(BOUTON_RETIRER))))
                .andExpect(content().string(not(containsString("/acceptation"))))
                .andExpect(content().string(not(containsString("/retrait"))));
    }

    /** Les trois routes sur C3 et C4, candidatures d'etu.gi2. */
    private void verifierRefusDAcces(String identifiant) throws Exception {
        mockMvc.perform(get(FICHE, 3).with(compte(identifiant)))
                .andExpect(status().isForbidden())
                .andExpect(content().string(not(containsString("API de gestion de stock"))));
        mockMvc.perform(action(ACCEPTATION, 3, identifiant).with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(action(RETRAIT, 4, identifiant).with(csrf())).andExpect(status().isForbidden());

        assertThat(statut(3L)).isEqualTo(StatutCandidature.RETENUE);
        assertThat(statut(4L)).isEqualTo(StatutCandidature.SOUMISE);
    }
}
