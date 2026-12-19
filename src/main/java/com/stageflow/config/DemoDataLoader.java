package com.stageflow.config;

import com.stageflow.domain.*;
import com.stageflow.repository.*;
import com.stageflow.service.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Données de démonstration entièrement fictives (ENF-03). Désactivable : stageflow.demo.enabled=false. */
@Component
@ConditionalOnProperty(name = "stageflow.demo.enabled", havingValue = "true", matchIfMissing = true)
public class DemoDataLoader implements ApplicationRunner {
    private final UtilisateurRepository utilisateurs;
    private final FiliereRepository filieres;
    private final EntrepriseRepository entreprises;
    private final OffreService offreService;
    private final CandidatureService candidatureService;
    private final PasswordEncoder encoder;
    private final String motDePasse;

    public DemoDataLoader(UtilisateurRepository utilisateurs, FiliereRepository filieres, EntrepriseRepository entreprises,
                          OffreService offreService, CandidatureService candidatureService, PasswordEncoder encoder,
                          @Value("${stageflow.demo.password:demo1234}") String motDePasse) {
        this.utilisateurs = utilisateurs;
        this.filieres = filieres;
        this.entreprises = entreprises;
        this.offreService = offreService;
        this.candidatureService = candidatureService;
        this.encoder = encoder;
        this.motDePasse = motDePasse;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (utilisateurs.count() > 0) return;
        Filiere info = filieres.save(new Filiere("Informatique"));
        Filiere gestion = filieres.save(new Filiere("Gestion"));
        Entreprise altea = entreprises.save(new Entreprise("Altéa Numérique"));
        Entreprise boreal = entreprises.save(new Entreprise("Boréal Conseil"));

        Utilisateur respInfo = utilisateur("resp.info", "Camille Durand", Role.RESPONSABLE, info, null);
        Utilisateur respGestion = utilisateur("resp.gestion", "Julien Moreau", Role.RESPONSABLE, gestion, null);
        Utilisateur tutAltea = utilisateur("tuteur.altea", "Marie Lefèvre", Role.TUTEUR, null, altea);
        Utilisateur tutBoreal = utilisateur("tuteur.boreal", "Paul Garnier", Role.TUTEUR, null, boreal);
        Utilisateur lea = utilisateur("lea.martin", "Léa Martin", Role.ETUDIANT, info, null);
        Utilisateur hugo = utilisateur("hugo.bernard", "Hugo Bernard", Role.ETUDIANT, info, null);
        Utilisateur sara = utilisateur("sara.benali", "Sara Benali", Role.ETUDIANT, info, null);
        Utilisateur nina = utilisateur("nina.petit", "Nina Petit", Role.ETUDIANT, gestion, null);
        utilisateur("yanis.roux", "Yanis Roux", Role.ETUDIANT, gestion, null);

        Offre dev = offre(tutAltea, info, "Développeur web junior", "Participation au développement d'une application Spring Boot.", 12, "Lyon", 2);
        Offre data = offre(tutAltea, info, "Analyste données", "Mise en place de tableaux de bord et nettoyage de données.", 16, "Paris", 1);
        Offre devops = offre(tutBoreal, info, "Assistant DevOps", "Automatisation de déploiements et supervision.", 10, "Lyon", 1);
        Offre compta = offre(tutBoreal, gestion, "Assistant contrôle de gestion", "Suivi budgétaire et reporting mensuel.", 12, "Nantes", 1);
        Offre marketing = offre(tutAltea, gestion, "Chargé de marketing digital", "Animation des réseaux sociaux et analyse d'audience.", 14, "Remote", 1);
        offre(tutAltea, info, "Testeur logiciel (brouillon)", "Rédaction de scénarios de test.", 8, "Lyon", 1);

        for (Offre o : new Offre[]{dev, data, devops}) {
            offreService.soumettre(o.getAuteur(), o.getId());
        }
        offreService.soumettre(tutBoreal, compta.getId());
        offreService.soumettre(tutAltea, marketing.getId());
        offreService.publier(respInfo, dev.getId());
        offreService.publier(respInfo, data.getId());
        offreService.publier(respGestion, compta.getId());
        offreService.refuser(respGestion, marketing.getId(), "Précisez les missions et la rémunération.");

        Candidature cLea = candidatureService.candidater(lea, dev.getId(), "Passionnée de Java, je souhaite rejoindre votre équipe.");
        candidatureService.mettreEnEtude(tutAltea, cLea.getId());
        candidatureService.candidater(lea, data.getId(), "Je suis intéressée par l'analyse de données.");
        candidatureService.candidater(hugo, dev.getId(), "Étudiant motivé, curieux des architectures web.");
        Candidature cSara = candidatureService.candidater(sara, dev.getId(), "Je cherche un stage de fin d'études en développement.");
        candidatureService.mettreEnEtude(tutAltea, cSara.getId());
        candidatureService.retenir(tutAltea, cSara.getId());
        candidatureService.candidater(nina, compta.getId(), "Rigoureuse, j'aimerais découvrir le contrôle de gestion.");
    }

    private Utilisateur utilisateur(String identifiant, String nom, Role role, Filiere filiere, Entreprise entreprise) {
        Utilisateur u = new Utilisateur();
        u.setIdentifiant(identifiant);
        u.setNomComplet(nom);
        u.setRole(role);
        u.setFiliere(filiere);
        u.setEntreprise(entreprise);
        u.setMotDePasseHash(encoder.encode(motDePasse));
        return utilisateurs.save(u);
    }

    private Offre offre(Utilisateur tuteur, Filiere filiere, String titre, String description, int duree, String lieu, int postes) {
        OffreForm f = new OffreForm();
        f.setTitre(titre);
        f.setDescription(description);
        f.setFiliereId(filiere.getId());
        f.setDureeSemaines(duree);
        f.setLieu(lieu);
        f.setNombrePostes(postes);
        return offreService.creer(tuteur, f);
    }
}
