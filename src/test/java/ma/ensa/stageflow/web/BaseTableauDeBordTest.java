package ma.ensa.stageflow.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

/** Socle des tests web d'US-08 : comptes de démonstration et URL du tableau de bord. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
abstract class BaseTableauDeBordTest {

    static final long GI = 1L;
    static final long GIND = 2L;
    static final long INCONNUE = 999L;

    static final String TABLEAU = "/responsable/filieres/{id}/tableau-de-bord";
    static final String RACCOURCI = "/responsable/tableau-de-bord";
    static final String ACCUEIL = "/responsable/accueil";

    @Autowired
    MockMvc mockMvc;
    @Autowired
    private UserDetailsService comptes;
    @Autowired
    private HistoriqueStatutRepository historiques;

    RequestPostProcessor compte(String identifiant) {
        return user(comptes.loadUserByUsername(identifiant));
    }

    long nombreDEntreesDHistorique() {
        return historiques.count();
    }
}
