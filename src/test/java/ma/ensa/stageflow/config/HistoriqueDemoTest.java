package ma.ensa.stageflow.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import ma.ensa.stageflow.domaine.Candidature;
import ma.ensa.stageflow.domaine.HistoriqueStatut;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.Role;
import ma.ensa.stageflow.domaine.TypeObjet;
import ma.ensa.stageflow.domaine.Utilisateur;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class HistoriqueDemoTest {

    private static final Set<String> PASSAGES_OFFRE = Set.of(
            "null>BROUILLON",
            "BROUILLON>SOUMISE",
            "SOUMISE>PUBLIEE",
            "SOUMISE>BROUILLON",
            "PUBLIEE>POURVUE");

    private static final Set<String> PASSAGES_CANDIDATURE = Set.of(
            "null>SOUMISE",
            "SOUMISE>EN_ETUDE",
            "EN_ETUDE>RETENUE",
            "EN_ETUDE>REFUSEE",
            "RETENUE>ACCEPTEE",
            "SOUMISE>RETIREE",
            "EN_ETUDE>RETIREE",
            "RETENUE>RETIREE");

    @Autowired
    private HistoriqueStatutRepository historiques;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private CandidatureRepository candidatures;

    // T-US01-24 — RG-01, RG-02
    @Test
    void retraceChaqueCycleDeVie() {
        assertThat(offres.findAll()).isNotEmpty().allSatisfy(offre -> verifierChaine(
                historiqueDe(TypeObjet.OFFRE, offre.getId()), PASSAGES_OFFRE, offre.getStatut().name()));
        assertThat(candidatures.findAll()).isNotEmpty().allSatisfy(candidature -> verifierChaine(
                historiqueDe(TypeObjet.CANDIDATURE, candidature.getId()), PASSAGES_CANDIDATURE,
                candidature.getStatut().name()));

        long attendues = offres.findAll().stream()
                .mapToLong(o -> historiqueDe(TypeObjet.OFFRE, o.getId()).size()).sum()
                + candidatures.findAll().stream()
                .mapToLong(c -> historiqueDe(TypeObjet.CANDIDATURE, c.getId()).size()).sum();
        assertThat(historiques.count()).as("aucune entrée orpheline").isEqualTo(attendues);
    }

    // T-US01-25 — RG-02, EF-04
    @Test
    void attribueAuteurDateEtMotif() {
        for (Offre offre : offres.findAll()) {
            List<HistoriqueStatut> entrees = historiqueDe(TypeObjet.OFFRE, offre.getId());
            verifierDates(entrees);
            entrees.forEach(entree -> verifierEntreeOffre(offre, entree));
        }
        for (Candidature candidature : candidatures.findAll()) {
            List<HistoriqueStatut> entrees = historiqueDe(TypeObjet.CANDIDATURE, candidature.getId());
            verifierDates(entrees);
            assertThat(entrees.getFirst().getDateHeure())
                    .as("candidature datée après la publication de son offre")
                    .isAfter(publication(candidature.getOffre()).getDateHeure());
            entrees.forEach(entree -> verifierEntreeCandidature(candidature, entree));
        }

        Offre refusee = offres.findAll().stream()
                .filter(o -> o.getTitre().equals("Refonte d'un intranet"))
                .findFirst().orElseThrow();
        assertThat(historiqueDe(TypeObjet.OFFRE, refusee.getId()))
                .filteredOn(e -> "SOUMISE".equals(e.getAncienStatut()) && "BROUILLON".equals(e.getNouveauStatut()))
                .hasSize(1);
    }

    private List<HistoriqueStatut> historiqueDe(TypeObjet type, Long id) {
        return historiques.findAll().stream()
                .filter(h -> h.getObjetType() == type && h.getObjetId().equals(id))
                .sorted(Comparator.comparing(HistoriqueStatut::getDateHeure))
                .toList();
    }

    private HistoriqueStatut publication(Offre offre) {
        return historiqueDe(TypeObjet.OFFRE, offre.getId()).stream()
                .filter(e -> "PUBLIEE".equals(e.getNouveauStatut()))
                .findFirst().orElseThrow();
    }

    private static void verifierChaine(List<HistoriqueStatut> entrees, Set<String> autorises, String actuel) {
        assertThat(entrees).isNotEmpty();
        String precedent = null;
        for (HistoriqueStatut entree : entrees) {
            assertThat(entree.getAncienStatut()).isEqualTo(precedent);
            assertThat(autorises).contains(entree.getAncienStatut() + ">" + entree.getNouveauStatut());
            precedent = entree.getNouveauStatut();
        }
        assertThat(precedent).isEqualTo(actuel);
    }

    private static void verifierDates(List<HistoriqueStatut> entrees) {
        assertThat(entrees).extracting(HistoriqueStatut::getDateHeure).doesNotHaveDuplicates();
    }

    private void verifierEntreeOffre(Offre offre, HistoriqueStatut entree) {
        Utilisateur auteur = entree.getAuteur();
        String passage = entree.getAncienStatut() + ">" + entree.getNouveauStatut();
        switch (passage) {
            case "null>BROUILLON", "BROUILLON>SOUMISE" -> {
                assertThat(auteur.getRole()).isEqualTo(Role.TUTEUR);
                assertThat(auteur.getEntreprise().getId()).isEqualTo(offre.getEntreprise().getId());
            }
            case "SOUMISE>PUBLIEE", "SOUMISE>BROUILLON" -> {
                assertThat(auteur.getRole()).isEqualTo(Role.RESPONSABLE);
                assertThat(auteur.getFiliere().getId()).isEqualTo(offre.getFiliereCiblee().getId());
            }
            default -> assertThat(candidatures.findAll())
                    .filteredOn(c -> c.getOffre().getId().equals(offre.getId()))
                    .extracting(c -> c.getEtudiant().getId())
                    .contains(auteur.getId());
        }
        if (passage.equals("SOUMISE>BROUILLON")) {
            assertThat(entree.getMotif()).isNotBlank();
        } else {
            assertThat(entree.getMotif()).isNull();
        }
    }

    private static void verifierEntreeCandidature(Candidature candidature, HistoriqueStatut entree) {
        Utilisateur auteur = entree.getAuteur();
        switch (entree.getNouveauStatut()) {
            case "EN_ETUDE", "RETENUE", "REFUSEE" -> {
                assertThat(auteur.getRole()).isEqualTo(Role.TUTEUR);
                assertThat(auteur.getEntreprise().getId())
                        .isEqualTo(candidature.getOffre().getEntreprise().getId());
            }
            default -> assertThat(auteur.getId()).isEqualTo(candidature.getEtudiant().getId());
        }
        assertThat(entree.getMotif()).isNull();
    }
}
