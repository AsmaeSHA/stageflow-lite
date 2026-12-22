package ma.ensa.stageflow;

import java.time.LocalDate;
import ma.ensa.stageflow.domaine.Entreprise;
import ma.ensa.stageflow.domaine.Filiere;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.persistance.EntrepriseRepository;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.OffreRepository;

/** Offres GI d'Atlas Logiciel préparées par un test d'US-09, dans sa transaction. */
public class FabriqueOffres {

    private final OffreRepository offres;
    private final FiliereRepository filieres;
    private final EntrepriseRepository entreprises;

    public FabriqueOffres(OffreRepository offres, FiliereRepository filieres, EntrepriseRepository entreprises) {
        this.offres = offres;
        this.filieres = filieres;
        this.entreprises = entreprises;
    }

    public Offre brouillon(String titre, String lieu, LocalDate dateLimite) {
        return offres.saveAndFlush(nouvelle(titre, lieu, dateLimite));
    }

    public Offre publiee(String titre, String lieu, LocalDate dateLimite) {
        Offre offre = nouvelle(titre, lieu, dateLimite);
        offre.soumettre();
        offre.publier();
        return offres.saveAndFlush(offre);
    }

    private Offre nouvelle(String titre, String lieu, LocalDate dateLimite) {
        Filiere gi = filieres.findAll().stream()
                .filter(f -> f.getCode().equals("GI"))
                .findFirst().orElseThrow();
        Entreprise atlas = entreprises.findAll().stream()
                .filter(e -> e.getNom().equals("Atlas Logiciel"))
                .findFirst().orElseThrow();
        Offre offre = Offre.creer(titre, "Description de test", gi, 8, lieu, 1, atlas);
        offre.fixerDateLimite(dateLimite);
        return offre;
    }
}
