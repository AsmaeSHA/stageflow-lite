package ma.ensa.stageflow.application;

import static ma.ensa.stageflow.HorlogeFigee.J;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;
import ma.ensa.stageflow.HorlogeFigee;
import ma.ensa.stageflow.FabriqueOffres;
import ma.ensa.stageflow.domaine.Candidature;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.domaine.Utilisateur;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.EntrepriseRepository;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

/** Consultation et candidature autour de la date limite (US-09). */
@SpringBootTest
@Import(HorlogeFigee.class)
@Transactional
class ServiceCandidatureDateLimiteTest {

    private static final String GI3 = "etu.gi3";
    private static final String GIND1 = "etu.gind1";
    private static final String LETTRE = "Lettre de motivation fictive.";
    private static final String MESSAGE = "La date limite de candidature est dépassée";

    @Autowired
    private ServiceCandidature service;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private FiliereRepository filieres;
    @Autowired
    private EntrepriseRepository entreprises;
    @Autowired
    private CandidatureRepository candidatures;
    @Autowired
    private HistoriqueStatutRepository historiques;
    @Autowired
    private UtilisateurRepository utilisateurs;

    private FabriqueOffres fabriqueOffres;

    @BeforeEach
    void preparer() {
        fabriqueOffres = new FabriqueOffres(offres, filieres, entreprises);
    }

    private Long publiee(String titre, LocalDate dateLimite) {
        return fabriqueOffres.publiee(titre, "Rabat", dateLimite).getId();
    }

    private Utilisateur etudiant(String identifiant) {
        return utilisateurs.findByIdentifiant(identifiant).orElseThrow();
    }

    // T-US09-08 — CA-2, CA-4
    @Test
    void neListePasUneOffreDontLaDateEstDepassee() {
        Long veille = publiee("Offre de la veille", J.minusDays(1));
        Long jourMeme = publiee("Offre du jour", J);
        Long lendemain = publiee("Offre du lendemain", J.plusDays(1));
        Long sansDate = publiee("Offre sans date", null);

        assertThat(service.listerOffres(GI3)).extracting(OffreOuverte::id)
                .contains(jourMeme, lendemain, sansDate)
                .doesNotContain(veille);
    }

    // T-US09-09 — CA-2
    @Test
    void neTrouvePasUneOffreExpireeQuiCorrespondALaRecherche() {
        fabriqueOffres.publiee("Stage zébulon expiré", "Ifrane", J.minusDays(1));
        Long ouverte = fabriqueOffres.publiee("Stage zébulon ouvert", "Ifrane", J).getId();

        assertThat(service.listerOffres(GI3, "zébulon", "Ifrane")).extracting(OffreOuverte::id)
                .containsExactly(ouverte);
    }

    // T-US09-10 — CA-2
    @Test
    void refuseLeDetailDUneOffreExpiree() {
        Long id = publiee("Offre expirée", J.minusDays(1));

        assertThatThrownBy(() -> service.consulter(id, GI3))
                .isInstanceOf(DateLimiteDepasseeException.class)
                .hasMessage(MESSAGE);
    }

    // T-US09-11 — CA-3
    @Test
    void refuseLaCandidatureApresLaDateSansRienEnregistrer() {
        Long id = publiee("Offre expirée", J.minusDays(1));
        long candidaturesAvant = candidatures.count();
        long historiquesAvant = historiques.count();

        assertThatThrownBy(() -> service.candidater(id, LETTRE, GI3))
                .isInstanceOf(DateLimiteDepasseeException.class)
                .hasMessage(MESSAGE);
        assertThat(candidatures.count()).isEqualTo(candidaturesAvant);
        assertThat(historiques.count()).isEqualTo(historiquesAvant);
    }

    // T-US09-12 — CA-4, RG-02
    @Test
    void accepteLaCandidatureLeJourMemeEtSansDate() {
        Long jourMeme = publiee("Offre du jour", J);
        Long sansDate = publiee("Offre sans date", null);
        long historiquesAvant = historiques.count();

        for (Long id : List.of(jourMeme, sansDate)) {
            assertThat(service.consulter(id, GI3).id()).isEqualTo(id);
            service.candidater(id, LETTRE, GI3);
        }

        assertThat(candidatures.findByEtudiantIdOrderById(etudiant(GI3).getId()))
                .filteredOn(c -> List.of(jourMeme, sansDate).contains(c.getOffre().getId()))
                .extracting(Candidature::getStatut)
                .containsExactly(StatutCandidature.SOUMISE, StatutCandidature.SOUMISE);
        assertThat(historiques.count()).isEqualTo(historiquesAvant + 2);
    }

    // T-US09-13 — EF-02, RG-03
    @Test
    void neRevelePasLaDateAUnEtudiantDUneAutreFiliere() {
        Long id = publiee("Offre expirée", J.minusDays(1));

        assertThatThrownBy(() -> service.consulter(id, GIND1))
                .isInstanceOf(AccessDeniedException.class)
                .isNotInstanceOf(DateLimiteDepasseeException.class);
        assertThatThrownBy(() -> service.candidater(id, LETTRE, GIND1))
                .isInstanceOf(AccessDeniedException.class)
                .isNotInstanceOf(DateLimiteDepasseeException.class);
    }

    // T-US09-14 — Q-24
    @Test
    void laisseAccepterUneCandidatureRetenueSurUneOffreExpiree() {
        Offre offre = fabriqueOffres.publiee("Offre expirée", "Rabat", J.minusDays(1));
        Candidature candidature = Candidature.soumettre(etudiant(GI3), offre, LETTRE, List.of());
        candidature.mettreEnEtude();
        candidature.retenir();
        Long idCandidature = candidatures.saveAndFlush(candidature).getId();
        long historiquesAvant = historiques.count();

        service.listerOffres(GI3);
        assertThatThrownBy(() -> service.consulter(offre.getId(), GI3))
                .isInstanceOf(DateLimiteDepasseeException.class);
        assertThat(historiques.count()).isEqualTo(historiquesAvant);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        assertThat(service.mesCandidatures(GI3)).extracting(CandidatureDeposee::id).contains(idCandidature);

        service.accepter(idCandidature, GI3);

        assertThat(candidature.getStatut()).isEqualTo(StatutCandidature.ACCEPTEE);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.POURVUE);
    }
}
