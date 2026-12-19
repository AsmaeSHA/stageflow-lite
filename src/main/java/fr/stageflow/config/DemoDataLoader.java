package fr.stageflow.config;

import fr.stageflow.domain.*;
import fr.stageflow.repository.*;
import fr.stageflow.service.CandidatureService;
import fr.stageflow.service.OffreForm;
import fr.stageflow.service.OffreService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Données de démonstration fictives. Les empreintes BCrypt sont lues dans demo-utilisateurs.csv ;
 * aucun mot de passe en clair n'apparaît dans le code.
 */
@Component
@ConditionalOnProperty(name = "stageflow.demo-data", havingValue = "true", matchIfMissing = true)
public class DemoDataLoader implements ApplicationRunner {
    private final FiliereRepository filieres;
    private final EntrepriseRepository entreprises;
    private final UtilisateurRepository utilisateurs;
    private final OffreService offreService;
    private final CandidatureService candidatureService;

    public DemoDataLoader(FiliereRepository filieres, EntrepriseRepository entreprises,
                          UtilisateurRepository utilisateurs, OffreService offreService,
                          CandidatureService candidatureService) {
        this.filieres = filieres;
        this.entreprises = entreprises;
        this.utilisateurs = utilisateurs;
        this.offreService = offreService;
        this.candidatureService = candidatureService;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws IOException {
        if (utilisateurs.count() > 0) {
            return;
        }
        Map<String, Filiere> fil = new HashMap<>();
        for (String nom : new String[]{"Informatique", "Gestion"}) {
            fil.put(nom, filieres.save(new Filiere(nom)));
        }
        Map<String, Entreprise> ent = new HashMap<>();
        for (String nom : new String[]{"TechNova", "Gestia Conseil"}) {
            ent.put(nom, entreprises.save(new Entreprise(nom)));
        }
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                new ClassPathResource("demo-utilisateurs.csv").getInputStream(), StandardCharsets.UTF_8))) {
            r.readLine();
            String ligne;
            while ((ligne = r.readLine()) != null) {
                if (ligne.isBlank()) {
                    continue;
                }
                String[] c = ligne.split(";", -1);
                utilisateurs.save(new Utilisateur(c[0], c[1], c[2], Role.valueOf(c[3]), fil.get(c[4]),
                        ent.get(c[5])));
            }
        }
        creerOffres(fil);
    }

    private void creerOffres(Map<String, Filiere> fil) {
        Utilisateur tn = utilisateurs.findByIdentifiant("tut.technova").orElseThrow();
        Utilisateur tg = utilisateurs.findByIdentifiant("tut.gestia").orElseThrow();
        Utilisateur ri = utilisateurs.findByIdentifiant("resp.info").orElseThrow();
        Utilisateur rg = utilisateurs.findByIdentifiant("resp.gestion").orElseThrow();
        Utilisateur amina = utilisateurs.findByIdentifiant("etu.info1").orElseThrow();

        Offre o1 = offreService.creer(tn, form("Développeur web Java", "Participation au développement d'une "
                + "application Spring Boot pour nos clients.", fil.get("Informatique"), 12, "Lyon", 2));
        Offre o2 = offreService.creer(tn, form("Analyste données", "Exploitation et visualisation de données "
                + "métier.", fil.get("Informatique"), 16, "Paris", 1));
        offreService.creer(tn, form("Assistant DevOps (brouillon)", "Automatisation des déploiements.",
                fil.get("Informatique"), 10, "Lyon", 1));
        Offre o4 = offreService.creer(tn, form("Support applicatif", "Support de niveau 2 sur nos outils.",
                fil.get("Informatique"), 8, "Nantes", 1));
        Offre o5 = offreService.creer(tg, form("Assistant contrôle de gestion", "Appui à la production des "
                + "tableaux de bord financiers.", fil.get("Gestion"), 20, "Lyon", 1));
        Offre o6 = offreService.creer(tg, form("Chargé de mission RH", "Aide au recrutement et à l'intégration.",
                fil.get("Gestion"), 14, "Bordeaux", 2));
        offreService.creer(tg, form("Assistant marketing", "Études de marché.", fil.get("Gestion"), 12,
                "Lyon", 1));

        offreService.soumettre(tn, o1.getId());
        offreService.publier(ri, o1.getId());
        offreService.soumettre(tn, o2.getId());
        offreService.publier(ri, o2.getId());
        offreService.soumettre(tn, o4.getId());
        offreService.soumettre(tg, o5.getId());
        offreService.publier(rg, o5.getId());
        offreService.soumettre(tg, o6.getId());
        offreService.publier(rg, o6.getId());

        Candidature c = candidatureService.candidater(amina, o1.getId(),
                "Passionnée de Java, je souhaite rejoindre votre équipe.");
        candidatureService.traiter(tn, c.getId(), StatutCandidature.EN_ETUDE);
    }

    private static OffreForm form(String titre, String description, Filiere filiere, int duree, String lieu,
                                  int postes) {
        OffreForm f = new OffreForm();
        f.setTitre(titre);
        f.setDescription(description);
        f.setFiliereId(filiere.getId());
        f.setDureeSemaines(duree);
        f.setLieu(lieu);
        f.setNombrePostes(postes);
        return f;
    }
}
