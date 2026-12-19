package fr.stageflow;

import fr.stageflow.domain.*;
import fr.stageflow.repository.*;
import fr.stageflow.service.OffreForm;
import fr.stageflow.service.OffreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Jeu de données de test : 2 filières, 2 entreprises, 2 étudiants (Info), 1 étudiant (Gestion), 2 tuteurs, 2 responsables. */
@Component
public class Fixtures {
    public static final String MDP = "motdepasse-de-test";

    @Autowired FiliereRepository filieres;
    @Autowired EntrepriseRepository entreprises;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired PasswordEncoder encoder;
    @Autowired OffreService offreService;

    public Filiere info, gestion;
    public Entreprise acme, globex;
    public Utilisateur etu1, etu2, etuGestion, tutAcme, tutGlobex, respInfo, respGestion;

    public Fixtures creer() {
        info = filieres.save(new Filiere("Informatique"));
        gestion = filieres.save(new Filiere("Gestion"));
        acme = entreprises.save(new Entreprise("Acme"));
        globex = entreprises.save(new Entreprise("Globex"));
        etu1 = user("etu1", Role.ETUDIANT, info, null);
        etu2 = user("etu2", Role.ETUDIANT, info, null);
        etuGestion = user("etu3", Role.ETUDIANT, gestion, null);
        tutAcme = user("tut-acme", Role.TUTEUR, null, acme);
        tutGlobex = user("tut-globex", Role.TUTEUR, null, globex);
        respInfo = user("resp-info", Role.RESPONSABLE, info, null);
        respGestion = user("resp-gestion", Role.RESPONSABLE, gestion, null);
        return this;
    }

    private Utilisateur user(String id, Role role, Filiere f, Entreprise e) {
        return utilisateurs.save(new Utilisateur(id, encoder.encode(MDP), id, role, f, e));
    }

    public OffreForm form(String titre, Filiere filiere, int postes) {
        OffreForm f = new OffreForm();
        f.setTitre(titre);
        f.setDescription("Description de " + titre);
        f.setFiliereId(filiere.getId());
        f.setDureeSemaines(12);
        f.setLieu("Lyon");
        f.setNombrePostes(postes);
        return f;
    }

    public Offre offreBrouillon(Utilisateur tuteur, String titre, Filiere filiere, int postes) {
        return offreService.creer(tuteur, form(titre, filiere, postes));
    }

    public Offre offrePubliee(Utilisateur tuteur, Utilisateur resp, String titre, Filiere filiere, int postes) {
        Offre o = offreBrouillon(tuteur, titre, filiere, postes);
        offreService.soumettre(tuteur, o.getId());
        offreService.publier(resp, o.getId());
        return o;
    }
}
