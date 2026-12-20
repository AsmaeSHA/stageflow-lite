package ma.ensa.stageflow.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

/** Socle des tests web d'US-03 : offres et comptes de démonstration. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
abstract class BaseValidationOffreTest {

    static final long O1_BROUILLON = 1L;
    static final long O2_SOUMISE = 2L;
    static final long O3_PUBLIEE = 3L;

    static final String LISTE = "/responsable/offres";
    static final String DETAIL = "/responsable/offres/{id}";
    static final String PUBLICATION = "/responsable/offres/{id}/publication";
    static final String REFUS = "/responsable/offres/{id}/refus";

    @Autowired
    MockMvc mockMvc;
    @Autowired
    private UserDetailsService comptes;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private HistoriqueStatutRepository historiques;

    RequestPostProcessor compte(String identifiant) {
        return user(comptes.loadUserByUsername(identifiant));
    }

    StatutOffre statut(long idOffre) {
        return offres.findById(idOffre).orElseThrow().getStatut();
    }

    long nombreDEntreesDHistorique() {
        return historiques.count();
    }
}
