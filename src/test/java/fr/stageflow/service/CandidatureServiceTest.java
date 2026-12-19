package fr.stageflow.service;

import fr.stageflow.domain.*;
import fr.stageflow.repository.CandidatureRepository;
import fr.stageflow.repository.OffreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CandidatureServiceTest {
    @Mock CandidatureRepository candidatures;
    @Mock OffreRepository offres;
    @Mock OffreService offreService;
    @Mock HistoriqueService historique;
    @InjectMocks CandidatureService service;

    Filiere info = withId(new Filiere("Info"), 1L);
    Filiere gestion = withId(new Filiere("Gestion"), 2L);
    Entreprise acme = withId(new Entreprise("Acme"), 1L);
    Utilisateur etudiant;
    Utilisateur tuteur;
    Offre offre;

    static <T> T withId(T o, Long id) {
        ReflectionTestUtils.setField(o, "id", id);
        return o;
    }

    @BeforeEach
    void init() {
        etudiant = withId(new Utilisateur("e", "h", "E", Role.ETUDIANT, info, null), 10L);
        tuteur = withId(new Utilisateur("t", "h", "T", Role.TUTEUR, null, acme), 11L);
        offre = withId(new Offre("t", "d", info, acme, tuteur, 10, "Lyon", 1), 100L);
        offre.setStatut(StatutOffre.PUBLIEE);
    }

    private Candidature candidature(StatutCandidature statut) {
        Candidature c = withId(new Candidature(offre, etudiant, "lettre"), 200L);
        c.setStatut(statut);
        return c;
    }

    @Test
    void candidatureValide() {
        when(offres.findById(100L)).thenReturn(Optional.of(offre));
        when(candidatures.save(any())).thenAnswer(i -> withId(i.getArgument(0), 200L));
        Candidature c = service.candidater(etudiant, 100L, "Bonjour");
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.SOUMISE);
        verify(historique).enregistrer(eq(HistoriqueStatut.TypeObjet.CANDIDATURE), eq(200L), isNull(),
                eq(StatutCandidature.SOUMISE), eq("e"), anyString());
    }

    @Test
    void refuseOffreAutreFiliere() {
        offre = withId(new Offre("t", "d", gestion, acme, tuteur, 10, "Lyon", 1), 100L);
        offre.setStatut(StatutOffre.PUBLIEE);
        when(offres.findById(100L)).thenReturn(Optional.of(offre));
        assertThatThrownBy(() -> service.candidater(etudiant, 100L, "x")).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void refuseOffreNonPubliee() {
        offre.setStatut(StatutOffre.SOUMISE);
        when(offres.findById(100L)).thenReturn(Optional.of(offre));
        assertThatThrownBy(() -> service.candidater(etudiant, 100L, "x")).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void refuseDoublon() {
        when(offres.findById(100L)).thenReturn(Optional.of(offre));
        when(candidatures.existsByOffreIdAndEtudiantId(100L, 10L)).thenReturn(true);
        assertThatThrownBy(() -> service.candidater(etudiant, 100L, "x"))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("déjà");
    }

    @Test
    void refuseSixiemeCandidatureActive() {
        when(offres.findById(100L)).thenReturn(Optional.of(offre));
        when(candidatures.countByEtudiantIdAndStatutIn(eq(10L), any())).thenReturn(5L);
        assertThatThrownBy(() -> service.candidater(etudiant, 100L, "x"))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("5");
    }

    @Test
    void refuseLettreVide() {
        when(offres.findById(100L)).thenReturn(Optional.of(offre));
        assertThatThrownBy(() -> service.candidater(etudiant, 100L, "  ")).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void refuseSiDejaPlace() {
        when(offres.findById(100L)).thenReturn(Optional.of(offre));
        when(candidatures.existsByEtudiantIdAndStatut(10L, StatutCandidature.ACCEPTEE)).thenReturn(true);
        assertThatThrownBy(() -> service.candidater(etudiant, 100L, "x")).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void tuteurNeCandidatePas() {
        assertThatThrownBy(() -> service.candidater(tuteur, 100L, "x")).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void traitementParLeTuteur() {
        Candidature c = candidature(StatutCandidature.SOUMISE);
        when(candidatures.findById(200L)).thenReturn(Optional.of(c));
        service.traiter(tuteur, 200L, StatutCandidature.EN_ETUDE);
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.EN_ETUDE);
    }

    @Test
    void tuteurNePeutPasSauterEtape() {
        Candidature c = candidature(StatutCandidature.SOUMISE);
        when(candidatures.findById(200L)).thenReturn(Optional.of(c));
        assertThatThrownBy(() -> service.traiter(tuteur, 200L, StatutCandidature.RETENUE))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void tuteurNePeutPasAccepter() {
        Candidature c = candidature(StatutCandidature.RETENUE);
        when(candidatures.findById(200L)).thenReturn(Optional.of(c));
        assertThatThrownBy(() -> service.traiter(tuteur, 200L, StatutCandidature.ACCEPTEE))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void tuteurAutreEntrepriseRefuse() {
        Utilisateur autre = withId(new Utilisateur("t2", "h", "T2", Role.TUTEUR, null,
                withId(new Entreprise("Autre"), 2L)), 12L);
        when(candidatures.findById(200L)).thenReturn(Optional.of(candidature(StatutCandidature.SOUMISE)));
        assertThatThrownBy(() -> service.traiter(autre, 200L, StatutCandidature.EN_ETUDE))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void acceptationAttribuePosteEtRetireLesAutres() {
        Candidature c = candidature(StatutCandidature.RETENUE);
        Candidature autre = withId(new Candidature(offre, etudiant, "l"), 201L);
        when(candidatures.findById(200L)).thenReturn(Optional.of(c));
        when(candidatures.findByEtudiantIdAndStatutIn(eq(10L), any())).thenReturn(List.of(c, autre));
        service.accepter(etudiant, 200L);
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.ACCEPTEE);
        assertThat(autre.getStatut()).isEqualTo(StatutCandidature.RETIREE);
        assertThat(offre.getPostesAttribues()).isEqualTo(1);
        verify(offreService).changerStatut(eq(offre), eq(StatutOffre.POURVUE), eq(etudiant), anyString());
    }

    @Test
    void offrePasPourvueTantQueDesPostesRestent() {
        offre = withId(new Offre("t", "d", info, acme, tuteur, 10, "Lyon", 2), 100L);
        Candidature c = candidature(StatutCandidature.RETENUE);
        when(candidatures.findById(200L)).thenReturn(Optional.of(c));
        service.accepter(etudiant, 200L);
        verify(offreService, never()).changerStatut(any(), any(), any(), any());
    }

    @Test
    void acceptationRefuseeSiNonRetenue() {
        when(candidatures.findById(200L)).thenReturn(Optional.of(candidature(StatutCandidature.EN_ETUDE)));
        assertThatThrownBy(() -> service.accepter(etudiant, 200L)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void acceptationRefuseeSiPlusDePoste() {
        offre.attribuerUnPoste();
        when(candidatures.findById(200L)).thenReturn(Optional.of(candidature(StatutCandidature.RETENUE)));
        assertThatThrownBy(() -> service.accepter(etudiant, 200L)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void acceptationRefuseeSiCandidatureDUnAutre() {
        Utilisateur autre = withId(new Utilisateur("e2", "h", "E2", Role.ETUDIANT, info, null), 20L);
        when(candidatures.findById(200L)).thenReturn(Optional.of(candidature(StatutCandidature.RETENUE)));
        assertThatThrownBy(() -> service.accepter(autre, 200L)).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void retraitPossibleAvantRetenue() {
        for (StatutCandidature s : new StatutCandidature[]{StatutCandidature.SOUMISE, StatutCandidature.EN_ETUDE}) {
            Candidature c = candidature(s);
            when(candidatures.findById(200L)).thenReturn(Optional.of(c));
            service.retirer(etudiant, 200L);
            assertThat(c.getStatut()).isEqualTo(StatutCandidature.RETIREE);
        }
    }

    @Test
    void retraitImpossibleSiRetenue() {
        when(candidatures.findById(200L)).thenReturn(Optional.of(candidature(StatutCandidature.RETENUE)));
        assertThatThrownBy(() -> service.retirer(etudiant, 200L)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void candidatureIntrouvable() {
        when(candidatures.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.retirer(etudiant, 999L)).isInstanceOf(RessourceIntrouvableException.class);
    }
}
