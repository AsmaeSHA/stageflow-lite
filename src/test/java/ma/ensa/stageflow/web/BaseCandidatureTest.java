package ma.ensa.stageflow.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

/** Socle des tests web d'US-05 : offres et comptes de démonstration. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
abstract class BaseCandidatureTest {

    static final long O3_PUBLIEE = 3L;
    static final long O4_PUBLIEE = 4L;
    static final long O9_PUBLIEE = 9L;
    static final long O10_PUBLIEE = 10L;

    static final String LISTE = "/etudiant/offres";
    static final String DETAIL = "/etudiant/offres/{id}";
    static final String ENVOI = "/etudiant/offres/{id}/candidature";
    static final String MES_CANDIDATURES = "/etudiant/candidatures";

    static final String LETTRE = "Lettre de motivation fictive.";

    @Autowired
    MockMvc mockMvc;
    @Autowired
    private UserDetailsService comptes;
    @Autowired
    CandidatureRepository candidatures;
    @Autowired
    private HistoriqueStatutRepository historiques;

    RequestPostProcessor compte(String identifiant) {
        return user(comptes.loadUserByUsername(identifiant));
    }

    MockHttpServletRequestBuilder envoi(long idOffre, String identifiant, String lettre) {
        return post(ENVOI, idOffre).param("lettreMotivation", lettre).with(compte(identifiant)).with(csrf());
    }

    long nombreDeCandidatures() {
        return candidatures.count();
    }

    long nombreDEntreesDHistorique() {
        return historiques.count();
    }
}
