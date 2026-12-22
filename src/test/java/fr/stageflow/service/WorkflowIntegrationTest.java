package fr.stageflow.service;

import fr.stageflow.Fixtures;
import fr.stageflow.domain.*;
import fr.stageflow.domain.HistoriqueStatut.TypeObjet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class WorkflowIntegrationTest {
    @Autowired Fixtures fx;
    @Autowired OffreService offres;
    @Autowired CandidatureService candidatures;
    @Autowired HistoriqueService historique;
    @Autowired StatistiqueService stats;

    @BeforeEach
    void setUp() {
        fx.creer();
    }

    @Test
    void offreCreeeEnBrouillonPuisSoumisePuisPubliee() {
        Offre o = fx.offreBrouillon(fx.tutAcme, "Dev", fx.info, 1);
        assertThat(o.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        offres.soumettre(fx.tutAcme, o.getId());
        offres.publier(fx.respInfo, o.getId());
        assertThat(o.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        var h = historique.lister(TypeObjet.OFFRE, o.getId());
        assertThat(h).extracting(HistoriqueStatut::getNouveauStatut).containsExactly("BROUILLON", "SOUMISE", "PUBLIEE");
        assertThat(h.get(2).getActeur()).isEqualTo("resp-info");
        assertThat(h.get(2).getAncienStatut()).isEqualTo("SOUMISE");
        assertThat(h.get(2).getDate()).isNotNull();
    }

    @Test
    void offreApresDateLimiteInvisibleEtCandidatureRefusee() {
        Offre o = fx.offrePubliee(fx.tutAcme, fx.respInfo, "Dev", fx.info, 2);
        o.setDateLimite(LocalDate.now().minusDays(1));
        assertThat(offres.rechercher(fx.etu1, "", "")).doesNotContain(o);
        assertThatThrownBy(() -> offres.offrePourEtudiant(fx.etu1, o.getId())).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> candidatures.candidater(fx.etu1, o.getId(), "Lettre"))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("date limite");
    }

    @Test
    void offreOuverteLeJourDeLaDateLimiteOuSansDateLimite() {
        Offre o = fx.offrePubliee(fx.tutAcme, fx.respInfo, "Dev", fx.info, 2);
        Offre sans = fx.offrePubliee(fx.tutAcme, fx.respInfo, "Ops", fx.info, 2);
        o.setDateLimite(LocalDate.now());
        assertThat(offres.rechercher(fx.etu1, "", "")).contains(o, sans);
        assertThat(candidatures.candidater(fx.etu1, o.getId(), "Lettre")).isNotNull();
    }

    @Test
    void transitionsInterditesPourOffre() {
        Offre o = fx.offreBrouillon(fx.tutAcme, "Dev", fx.info, 1);
        assertThatThrownBy(() -> offres.publier(fx.respInfo, o.getId()))
                .isInstanceOf(AccessDeniedException.class); // brouillon invisible du responsable
        offres.soumettre(fx.tutAcme, o.getId());
        assertThatThrownBy(() -> offres.soumettre(fx.tutAcme, o.getId())).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void refusRenvoieEnBrouillonAvecMotif() {
        Offre o = fx.offreBrouillon(fx.tutAcme, "Dev", fx.info, 1);
        offres.soumettre(fx.tutAcme, o.getId());
        assertThatThrownBy(() -> offres.refuser(fx.respInfo, o.getId(), " "))
                .isInstanceOf(RegleMetierException.class);
        offres.refuser(fx.respInfo, o.getId(), "Description trop vague");
        assertThat(o.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(o.getMotifRefus()).isEqualTo("Description trop vague");
        assertThat(historique.lister(TypeObjet.OFFRE, o.getId())).hasSize(3);
    }

    @Test
    void seulLeResponsableDeLaFiliereCiblee() {
        Offre o = fx.offreBrouillon(fx.tutAcme, "Dev", fx.info, 1);
        offres.soumettre(fx.tutAcme, o.getId());
        assertThatThrownBy(() -> offres.publier(fx.respGestion, o.getId())).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> offres.publier(fx.tutAcme, o.getId())).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void modificationReserveeAuBrouillonDeSonEntreprise() {
        Offre o = fx.offreBrouillon(fx.tutAcme, "Dev", fx.info, 1);
        OffreForm f = fx.form("Dev 2", fx.info, 2);
        assertThatThrownBy(() -> offres.modifier(fx.tutGlobex, o.getId(), f)).isInstanceOf(AccessDeniedException.class);
        offres.modifier(fx.tutAcme, o.getId(), f);
        assertThat(o.getTitre()).isEqualTo("Dev 2");
        offres.soumettre(fx.tutAcme, o.getId());
        assertThatThrownBy(() -> offres.modifier(fx.tutAcme, o.getId(), f)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void rechercheParMotCleEtLieuLimiteeALaFiliere() {
        fx.offrePubliee(fx.tutAcme, fx.respInfo, "Développeur Java", fx.info, 1);
        fx.offrePubliee(fx.tutAcme, fx.respInfo, "Analyste", fx.info, 1);
        fx.offreBrouillon(fx.tutAcme, "Java caché", fx.info, 1);
        fx.offrePubliee(fx.tutGlobex, fx.respGestion, "Java gestion", fx.gestion, 1);
        assertThat(offres.rechercher(fx.etu1, "", "")).hasSize(2);
        assertThat(offres.rechercher(fx.etu1, "JAVA", "")).extracting(Offre::getTitre)
                .containsExactly("Développeur Java");
        assertThat(offres.rechercher(fx.etu1, "", "lyon")).hasSize(2);
        assertThat(offres.rechercher(fx.etu1, "", "paris")).isEmpty();
        assertThat(offres.rechercher(fx.etuGestion, "java", "")).hasSize(1);
    }

    @Test
    void acceptationRetireLesAutresEtPourvoitLOffre() {
        Offre o1 = fx.offrePubliee(fx.tutAcme, fx.respInfo, "O1", fx.info, 1);
        Offre o2 = fx.offrePubliee(fx.tutGlobex, fx.respInfo, "O2", fx.info, 1);
        Candidature c1 = candidatures.candidater(fx.etu1, o1.getId(), "lettre 1");
        Candidature c2 = candidatures.candidater(fx.etu1, o2.getId(), "lettre 2");
        candidatures.traiter(fx.tutAcme, c1.getId(), StatutCandidature.EN_ETUDE);
        candidatures.traiter(fx.tutAcme, c1.getId(), StatutCandidature.RETENUE);

        candidatures.accepter(fx.etu1, c1.getId());

        assertThat(c1.getStatut()).isEqualTo(StatutCandidature.ACCEPTEE);
        assertThat(c2.getStatut()).isEqualTo(StatutCandidature.RETIREE);
        assertThat(o1.getPostesAttribues()).isEqualTo(1);
        assertThat(o1.getStatut()).isEqualTo(StatutOffre.POURVUE);
        assertThat(o2.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        assertThat(historique.lister(TypeObjet.CANDIDATURE, c2.getId()))
                .extracting(HistoriqueStatut::getNouveauStatut).containsExactly("SOUMISE", "RETIREE");
        var hOffre = historique.lister(TypeObjet.OFFRE, o1.getId());
        assertThat(hOffre.get(hOffre.size() - 1).getNouveauStatut()).isEqualTo("POURVUE");

        TableauDeBord t = stats.tableauDeBord(fx.respInfo);
        assertThat(t.tauxPlacement()).isEqualTo(50.0);
        assertThat(t.nombreCandidatures()).isEqualTo(2);
        assertThat(t.offresParStatut().get(StatutOffre.POURVUE)).isEqualTo(1);
        assertThat(t.offresParStatut().get(StatutOffre.PUBLIEE)).isEqualTo(1);
        assertThat(stats.tableauDeBord(fx.respGestion).tauxPlacement()).isZero();
    }

    @Test
    void offreAPlusieursPostesResteOuverteJusquAuDernier() {
        Offre o = fx.offrePubliee(fx.tutAcme, fx.respInfo, "O", fx.info, 2);
        Candidature a = candidatures.candidater(fx.etu1, o.getId(), "a");
        Candidature b = candidatures.candidater(fx.etu2, o.getId(), "b");
        for (Candidature c : new Candidature[]{a, b}) {
            candidatures.traiter(fx.tutAcme, c.getId(), StatutCandidature.EN_ETUDE);
            candidatures.traiter(fx.tutAcme, c.getId(), StatutCandidature.RETENUE);
        }
        candidatures.accepter(fx.etu1, a.getId());
        assertThat(o.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        candidatures.accepter(fx.etu2, b.getId());
        assertThat(o.getStatut()).isEqualTo(StatutOffre.POURVUE);
    }

    @Test
    void limiteDeCinqCandidaturesActivesEtUniciteParOffre() {
        for (int i = 0; i < 5; i++) {
            Offre o = fx.offrePubliee(fx.tutAcme, fx.respInfo, "O" + i, fx.info, 1);
            candidatures.candidater(fx.etu1, o.getId(), "l");
        }
        Offre sixieme = fx.offrePubliee(fx.tutAcme, fx.respInfo, "O6", fx.info, 1);
        assertThatThrownBy(() -> candidatures.candidater(fx.etu1, sixieme.getId(), "l"))
                .isInstanceOf(RegleMetierException.class);
        // retirer une candidature libère une place
        var mesCandidatures = candidatures.mesCandidatures(fx.etu1);
        candidatures.retirer(fx.etu1, mesCandidatures.get(mesCandidatures.size() - 1).getId());
        candidatures.candidater(fx.etu1, sixieme.getId(), "l");
        assertThatThrownBy(() -> candidatures.candidater(fx.etu1, sixieme.getId(), "l"))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void candidatureInterditeHorsFiliereOuHorsPublication() {
        Offre gest = fx.offrePubliee(fx.tutGlobex, fx.respGestion, "G", fx.gestion, 1);
        Offre brouillon = fx.offreBrouillon(fx.tutAcme, "B", fx.info, 1);
        assertThatThrownBy(() -> candidatures.candidater(fx.etu1, gest.getId(), "l"))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> candidatures.candidater(fx.etu1, brouillon.getId(), "l"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void cloisonnementDesCandidatures() {
        Offre o = fx.offrePubliee(fx.tutAcme, fx.respInfo, "O", fx.info, 1);
        Candidature c = candidatures.candidater(fx.etu1, o.getId(), "l");
        assertThatThrownBy(() -> candidatures.candidaturePourEtudiant(fx.etu2, c.getId()))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> candidatures.candidaturePourTuteur(fx.tutGlobex, c.getId()))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> candidatures.candidaturesDeLOffre(fx.tutGlobex, o.getId()))
                .isInstanceOf(AccessDeniedException.class);
        assertThat(candidatures.candidaturesDeLEntreprise(fx.tutAcme)).hasSize(1);
        assertThat(candidatures.candidaturesDeLEntreprise(fx.tutGlobex)).isEmpty();
        assertThat(offres.offresDeLEntreprise(fx.tutGlobex)).isEmpty();
        assertThat(offres.offresDeLaFiliere(fx.respGestion)).isEmpty();
        assertThat(offres.offresDeLaFiliere(fx.respInfo)).hasSize(1);
    }

    @Test
    void etudiantPlaceNePeutPlusCandidater() {
        Offre o1 = fx.offrePubliee(fx.tutAcme, fx.respInfo, "O1", fx.info, 1);
        Offre o2 = fx.offrePubliee(fx.tutAcme, fx.respInfo, "O2", fx.info, 1);
        Candidature c = candidatures.candidater(fx.etu1, o1.getId(), "l");
        candidatures.traiter(fx.tutAcme, c.getId(), StatutCandidature.EN_ETUDE);
        candidatures.traiter(fx.tutAcme, c.getId(), StatutCandidature.RETENUE);
        candidatures.accepter(fx.etu1, c.getId());
        assertThatThrownBy(() -> candidatures.candidater(fx.etu1, o2.getId(), "l"))
                .isInstanceOf(RegleMetierException.class);
    }
}
