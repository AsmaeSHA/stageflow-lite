package ma.ensa.stageflow.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.domaine.TypeObjet;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

class ValidationOffreControllerTest extends BaseValidationOffreTest {

    private static final String TITRE_O2 = "Application mobile de planning";

    @Autowired
    private HistoriqueStatutRepository entrees;

    // T-US03-11 — CA-1
    @Test
    void afficheLesOffresAValider() throws Exception {
        mockMvc.perform(get("/responsable/accueil").with(compte("resp.gi")))
                .andExpect(content().string(containsString("href=\"/responsable/offres\"")));

        mockMvc.perform(get(LISTE).with(compte("resp.gi")))
                .andExpect(status().isOk())
                .andExpect(view().name("responsable/offres"))
                .andExpect(content().string(containsString(TITRE_O2)))
                .andExpect(content().string(not(containsString("API de gestion de stock"))));
    }

    // T-US03-12 — EF-04
    @Test
    void signaleUneListeVide() throws Exception {
        mockMvc.perform(get(LISTE).with(compte("resp.gind")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aucune offre à valider")));
    }

    // T-US03-13 — CA-1, CA-2
    @Test
    void proposeLesActionsSurUneOffreSoumise() throws Exception {
        mockMvc.perform(get(DETAIL, O2_SOUMISE).with(compte("resp.gi")))
                .andExpect(status().isOk())
                .andExpect(view().name("responsable/offre"))
                .andExpect(content().string(containsString(TITRE_O2)))
                .andExpect(content().string(containsString("action=\"/responsable/offres/2/publication\"")))
                .andExpect(content().string(containsString("action=\"/responsable/offres/2/refus\"")))
                .andExpect(content().string(containsString("name=\"motif\"")))
                .andExpect(content().string(containsString("Publier")))
                .andExpect(content().string(containsString("Refuser")));
    }

    // T-US03-14 — CA-3
    @Test
    void afficheUneOffreNonSoumiseEnLectureSeule() throws Exception {
        mockMvc.perform(get(DETAIL, O3_PUBLIEE).with(compte("resp.gi")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("API de gestion de stock")))
                .andExpect(content().string(not(containsString("/publication"))))
                .andExpect(content().string(not(containsString("/refus"))))
                .andExpect(content().string(not(containsString("name=\"motif\""))));
    }

    // T-US03-15 — CA-1
    @Test
    void publieDepuisLeFormulaire() throws Exception {
        MvcResult resultat = mockMvc.perform(envoiPublication(O2_SOUMISE))
                .andExpect(redirectedUrl(LISTE))
                .andReturn();

        assertThat(statut(O2_SOUMISE)).isEqualTo(StatutOffre.PUBLIEE);
        verifierLeMessage(resultat, LISTE, "Offre publiée");
    }

    // T-US03-16 — CA-2
    @Test
    void refuseDepuisLeFormulaire() throws Exception {
        MvcResult resultat = mockMvc.perform(envoiRefus(O2_SOUMISE, "Missions à préciser."))
                .andExpect(redirectedUrl(LISTE))
                .andReturn();

        assertThat(statut(O2_SOUMISE)).isEqualTo(StatutOffre.BROUILLON);
        verifierLeMessage(resultat, LISTE, "Offre refusée");
    }

    // T-US03-17 — CA-2
    @Test
    void rejetteUnRefusSansMotif() throws Exception {
        verifierLeRejetDuMotif("   ", "Le motif est obligatoire");
    }

    // T-US03-18 — Q-16
    @Test
    void rejetteUnMotifTropLong() throws Exception {
        verifierLeRejetDuMotif("a".repeat(501), "500 caractères");
    }

    // T-US03-19 — Q-16
    @Test
    void compteUnRetourALaLignePourUnCaractere() throws Exception {
        String saisi = "a".repeat(249) + "\r\n" + "b".repeat(250);

        mockMvc.perform(envoiRefus(O2_SOUMISE, saisi)).andExpect(redirectedUrl(LISTE));

        assertThat(statut(O2_SOUMISE)).isEqualTo(StatutOffre.BROUILLON);
        assertThat(entrees.findAll())
                .filteredOn(h -> h.getObjetType() == TypeObjet.OFFRE && h.getObjetId() == O2_SOUMISE)
                .extracting(h -> h.getMotif())
                .contains(saisi.replace("\r\n", "\n"));
    }

    // T-US03-20 — CA-3, RG-01 (O1 brouillon, O3 publiée, O5 pourvue)
    @ParameterizedTest
    @ValueSource(longs = {1L, 3L, 5L})
    void refuseLesActionsSurUneOffreNonSoumise(long id) throws Exception {
        StatutOffre avant = statut(id);
        long historique = nombreDEntreesDHistorique();
        String detail = LISTE + "/" + id;

        for (MockHttpServletRequestBuilder envoi : new MockHttpServletRequestBuilder[] {
                envoiPublication(id), envoiRefus(id, "Motif")}) {
            MvcResult resultat = mockMvc.perform(envoi)
                    .andExpect(redirectedUrl(detail))
                    .andReturn();
            verifierLeMessage(resultat, detail, "pas soumise");
        }

        assertThat(statut(id)).isEqualTo(avant);
        assertThat(nombreDEntreesDHistorique()).isEqualTo(historique);
    }

    // T-US03-21 — CA-3
    @Test
    void repond404PourUneOffreInconnue() throws Exception {
        long inconnue = 999_999L;

        mockMvc.perform(get(DETAIL, inconnue).with(compte("resp.gi"))).andExpect(status().isNotFound());
        mockMvc.perform(envoiPublication(inconnue)).andExpect(status().isNotFound());
        mockMvc.perform(envoiRefus(inconnue, "Motif")).andExpect(status().isNotFound());
    }

    private MockHttpServletRequestBuilder envoiPublication(long id) {
        return post(PUBLICATION, id).with(compte("resp.gi")).with(csrf());
    }

    private MockHttpServletRequestBuilder envoiRefus(long id, String motif) {
        return post(REFUS, id).param("motif", motif).with(compte("resp.gi")).with(csrf());
    }

    /** Affiche la page cible de la redirection et y cherche le message. */
    private void verifierLeMessage(MvcResult resultat, String cible, String extrait) throws Exception {
        mockMvc.perform(get(cible).with(compte("resp.gi")).flashAttrs(resultat.getFlashMap()))
                .andExpect(content().string(containsString(extrait)));
    }

    private void verifierLeRejetDuMotif(String motif, String message) throws Exception {
        long historique = nombreDEntreesDHistorique();

        mockMvc.perform(envoiRefus(O2_SOUMISE, motif))
                .andExpect(status().isOk())
                .andExpect(view().name("responsable/offre"))
                .andExpect(model().attributeHasFieldErrors("refus", "motif"))
                .andExpect(content().string(containsString(message)));

        assertThat(statut(O2_SOUMISE)).isEqualTo(StatutOffre.SOUMISE);
        assertThat(nombreDEntreesDHistorique()).isEqualTo(historique);
    }
}
