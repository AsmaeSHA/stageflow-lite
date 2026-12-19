package com.stageflow.service;

import com.stageflow.domain.*;
import com.stageflow.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/** Chaque test s'exécute dans une transaction annulée à la fin ; les données de démonstration servent de base. */
@SpringBootTest
@Transactional
abstract class ServiceTestBase {
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired FiliereRepository filieres;
    @Autowired OffreRepository offreRepository;
    @Autowired CandidatureRepository candidatureRepository;
    @Autowired OffreService offreService;
    @Autowired CandidatureService candidatureService;
    @Autowired TableauDeBordService tableauDeBordService;
    @Autowired HistoriqueService historiqueService;

    Utilisateur user(String identifiant) {
        return utilisateurs.findByIdentifiant(identifiant).orElseThrow();
    }

    Offre offreParTitre(String titre) {
        return offreRepository.findAll().stream().filter(o -> o.getTitre().equals(titre)).findFirst().orElseThrow();
    }

    OffreForm form(String titre, Long filiereId, int postes) {
        OffreForm f = new OffreForm();
        f.setTitre(titre);
        f.setDescription("Description de " + titre);
        f.setFiliereId(filiereId);
        f.setDureeSemaines(8);
        f.setLieu("Lille");
        f.setNombrePostes(postes);
        return f;
    }

    /** Crée une offre, la soumet et la publie. */
    Offre offrePubliee(String titre, int postes) {
        Utilisateur tuteur = user("tuteur.altea");
        Long infoId = user("resp.info").getFiliere().getId();
        Offre o = offreService.creer(tuteur, form(titre, infoId, postes));
        offreService.soumettre(tuteur, o.getId());
        offreService.publier(user("resp.info"), o.getId());
        return o;
    }
}
