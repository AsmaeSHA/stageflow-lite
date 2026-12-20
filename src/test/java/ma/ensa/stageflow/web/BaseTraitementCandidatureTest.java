package ma.ensa.stageflow.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

/** Socle des tests web d'US-06 : candidatures et comptes de démonstration. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
abstract class BaseTraitementCandidatureTest {

    static final long C3_RETENUE_ATLAS = 3L;
    static final long C4_SOUMISE_RIF = 4L;
    static final long C5_EN_ETUDE_ATLAS = 5L;
    static final long C8_SOUMISE_ATLAS = 8L;
    static final long INCONNUE = 9999L;

    static final String LISTE = "/tuteur/candidatures";
    static final String DETAIL = "/tuteur/candidatures/{id}";
    static final String ETUDE = "/tuteur/candidatures/{id}/etude";
    static final String RETENUE = "/tuteur/candidatures/{id}/retenue";
    static final String REFUS = "/tuteur/candidatures/{id}/refus";

    @Autowired
    MockMvc mockMvc;
    @Autowired
    private UserDetailsService comptes;
    @Autowired
    private CandidatureRepository candidatures;
    @Autowired
    private HistoriqueStatutRepository historiques;

    RequestPostProcessor compte(String identifiant) {
        return user(comptes.loadUserByUsername(identifiant));
    }

    StatutCandidature statut(long idCandidature) {
        return candidatures.findById(idCandidature).orElseThrow().getStatut();
    }

    long nombreDEntreesDHistorique() {
        return historiques.count();
    }
}
