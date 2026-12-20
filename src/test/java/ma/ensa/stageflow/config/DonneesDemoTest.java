package ma.ensa.stageflow.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import ma.ensa.stageflow.domaine.Candidature;
import ma.ensa.stageflow.domaine.Entreprise;
import ma.ensa.stageflow.domaine.Filiere;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.Role;
import ma.ensa.stageflow.domaine.StatutCandidature;
import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.domaine.Utilisateur;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.EntrepriseRepository;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class DonneesDemoTest {

    private static final Pattern LIGNE_MOT_DE_PASSE = Pattern.compile(
            "^Mot de passe de démonstration \\(fictif\\) : `([^`]+)`\\s*$", Pattern.MULTILINE);

    @Autowired
    private FiliereRepository filieres;
    @Autowired
    private EntrepriseRepository entreprises;
    @Autowired
    private UtilisateurRepository utilisateurs;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private CandidatureRepository candidatures;
    @Autowired
    private PasswordEncoder encodeur;

    // T-US01-17 — CA-2
    @Test
    void contientLesFilieresEntreprisesEtComptes() {
        assertThat(filieres.findAll()).extracting(Filiere::getCode).containsExactlyInAnyOrder("GI", "GIND");
        assertThat(entreprises.findAll()).extracting(Entreprise::getNom)
                .containsExactlyInAnyOrder("Atlas Logiciel", "Rif Industrie");
        assertThat(utilisateurs.findAll())
                .extracting(Utilisateur::getIdentifiant, Utilisateur::getNomAffiche, Utilisateur::getRole,
                        u -> u.getFiliere() == null ? null : u.getFiliere().getCode(),
                        u -> u.getEntreprise() == null ? null : u.getEntreprise().getNom())
                .containsExactlyInAnyOrder(
                        tuple("etu.gi1", "Étudiant GI 1", Role.ETUDIANT, "GI", null),
                        tuple("etu.gi2", "Étudiant GI 2", Role.ETUDIANT, "GI", null),
                        tuple("etu.gi3", "Étudiant GI 3", Role.ETUDIANT, "GI", null),
                        tuple("etu.gind1", "Étudiant GIND 1", Role.ETUDIANT, "GIND", null),
                        tuple("resp.gi", "Responsable GI", Role.RESPONSABLE, "GI", null),
                        tuple("resp.gind", "Responsable GIND", Role.RESPONSABLE, "GIND", null),
                        tuple("tuteur.atlas", "Tuteur Atlas", Role.TUTEUR, null, "Atlas Logiciel"),
                        tuple("tuteur.rif", "Tuteur Rif", Role.TUTEUR, null, "Rif Industrie"));
    }

    // T-US01-18 — CA-2
    @Test
    void couvreTousLesStatuts() {
        assertThat(offres.findAll())
                .extracting(Offre::getTitre, o -> o.getEntreprise().getNom(),
                        o -> o.getFiliereCiblee().getCode(), Offre::getNombrePostes,
                        Offre::getPostesAttribues, Offre::getStatut)
                .containsExactlyInAnyOrder(
                        tuple("Refonte d'un intranet", "Atlas Logiciel", "GI", 1, 0, StatutOffre.BROUILLON),
                        tuple("Application mobile de planning", "Atlas Logiciel", "GI", 1, 0, StatutOffre.SOUMISE),
                        tuple("API de gestion de stock", "Atlas Logiciel", "GI", 2, 0, StatutOffre.PUBLIEE),
                        tuple("Tableau de suivi de production", "Rif Industrie", "GI", 1, 0, StatutOffre.PUBLIEE),
                        tuple("Automatisation des tests", "Rif Industrie", "GI", 1, 1, StatutOffre.POURVUE),
                        tuple("Optimisation d'un atelier", "Rif Industrie", "GIND", 2, 0, StatutOffre.PUBLIEE),
                        tuple("Portail de réservation de salles", "Atlas Logiciel", "GI", 1, 0, StatutOffre.PUBLIEE),
                        tuple("Supervision de capteurs", "Rif Industrie", "GI", 1, 0, StatutOffre.PUBLIEE),
                        tuple("Outil de gestion des tickets", "Atlas Logiciel", "GI", 1, 0, StatutOffre.PUBLIEE),
                        tuple("Tableau de bord qualité", "Rif Industrie", "GI", 1, 0, StatutOffre.PUBLIEE));
        assertThat(candidatures.findAll())
                .extracting(c -> c.getEtudiant().getIdentifiant(), c -> c.getOffre().getTitre(),
                        Candidature::getStatut)
                .containsExactlyInAnyOrder(
                        tuple("etu.gi1", "Automatisation des tests", StatutCandidature.ACCEPTEE),
                        tuple("etu.gi1", "API de gestion de stock", StatutCandidature.RETIREE),
                        tuple("etu.gi2", "API de gestion de stock", StatutCandidature.RETENUE),
                        tuple("etu.gi2", "Tableau de suivi de production", StatutCandidature.SOUMISE),
                        tuple("etu.gi3", "API de gestion de stock", StatutCandidature.EN_ETUDE),
                        tuple("etu.gi3", "Tableau de suivi de production", StatutCandidature.REFUSEE),
                        tuple("etu.gind1", "Optimisation d'un atelier", StatutCandidature.SOUMISE),
                        tuple("etu.gi2", "Portail de réservation de salles", StatutCandidature.SOUMISE),
                        tuple("etu.gi2", "Supervision de capteurs", StatutCandidature.EN_ETUDE));
    }

    // T-US01-19 — ENF-01
    @Test
    void stockeUniquementDesEmpreintesBCrypt() {
        assertThat(utilisateurs.findAll()).isNotEmpty().allSatisfy(u ->
                assertThat(u.getMotDePasseHash()).matches("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$"));
    }

    // T-US01-20 — CA-1, CA-2
    @Test
    void permetDeSeConnecterAvecLeMotDePasseDuReadme() throws IOException {
        Matcher ligne = LIGNE_MOT_DE_PASSE.matcher(
                Files.readString(Path.of("README.md"), StandardCharsets.UTF_8));
        assertThat(ligne.find())
                .as("README.md doit contenir la ligne « Mot de passe de démonstration (fictif) : `…` »")
                .isTrue();
        String motDePasse = ligne.group(1);

        assertThat(utilisateurs.findAll()).hasSize(8).allSatisfy(u ->
                assertThat(encodeur.matches(motDePasse, u.getMotDePasseHash()))
                        .as("le mot de passe du README doit ouvrir le compte %s", u.getIdentifiant())
                        .isTrue());
    }

    // T-US01-21 — EF-06, RG-03
    @Test
    void respecteLesInvariantsDesCandidatures() {
        List<Candidature> toutes = candidatures.findAll();
        assertThat(toutes).isNotEmpty();
        assertThat(toutes)
                .extracting(c -> c.getEtudiant().getIdentifiant() + "/" + c.getOffre().getId())
                .doesNotHaveDuplicates();
        assertThat(toutes).allSatisfy(c -> {
            assertThat(c.getEtudiant().getRole()).isEqualTo(Role.ETUDIANT);
            assertThat(c.getEtudiant().getFiliere().getCode())
                    .isEqualTo(c.getOffre().getFiliereCiblee().getCode());
            assertThat(c.getOffre().getStatut()).isIn(StatutOffre.PUBLIEE, StatutOffre.POURVUE);
        });

        Map<String, List<Candidature>> parEtudiant = toutes.stream()
                .collect(Collectors.groupingBy(c -> c.getEtudiant().getIdentifiant()));
        assertThat(parEtudiant.values()).allSatisfy(liste -> {
            long actives = liste.stream().filter(DonneesDemoTest::estActive).count();
            long acceptees = liste.stream()
                    .filter(c -> c.getStatut() == StatutCandidature.ACCEPTEE).count();
            assertThat(actives).isLessThanOrEqualTo(5);
            assertThat(acceptees).isLessThanOrEqualTo(1);
            if (acceptees == 1) {
                assertThat(actives).isZero();
            }
        });
    }

    // T-US01-22 — EF-08
    @Test
    void respecteLesPostesAttribues() {
        List<Candidature> toutes = candidatures.findAll();

        assertThat(offres.findAll()).isNotEmpty().allSatisfy(offre -> {
            long acceptees = toutes.stream()
                    .filter(c -> c.getOffre().getId().equals(offre.getId()))
                    .filter(c -> c.getStatut() == StatutCandidature.ACCEPTEE)
                    .count();
            assertThat((long) offre.getPostesAttribues()).isEqualTo(acceptees);
            assertThat(offre.getPostesAttribues()).isBetween(0, offre.getNombrePostes());
            assertThat(offre.getStatut() == StatutOffre.POURVUE)
                    .isEqualTo(offre.getPostesAttribues().equals(offre.getNombrePostes()));
        });
    }

    // T-US01-23 — EF-06
    @Test
    void prepareLaLimiteDesCinqCandidatures() {
        List<Candidature> deGi2 = candidatures.findAll().stream()
                .filter(c -> c.getEtudiant().getIdentifiant().equals("etu.gi2"))
                .toList();

        assertThat(deGi2).filteredOn(DonneesDemoTest::estActive).hasSize(4);
        assertThat(deGi2).extracting(c -> c.getOffre().getTitre())
                .doesNotContain("Outil de gestion des tickets", "Tableau de bord qualité");
    }

    private static boolean estActive(Candidature candidature) {
        return switch (candidature.getStatut()) {
            case SOUMISE, EN_ETUDE, RETENUE -> true;
            case REFUSEE, ACCEPTEE, RETIREE -> false;
        };
    }
}
