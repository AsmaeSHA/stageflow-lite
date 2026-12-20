package ma.ensa.stageflow.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ma.ensa.stageflow.domaine.Filiere;
import ma.ensa.stageflow.domaine.Role;
import ma.ensa.stageflow.domaine.Utilisateur;
import ma.ensa.stageflow.persistance.FiliereRepository;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Rendu de la liste des offres et du formulaire de recherche (US-04, EF-05). */
class RechercheOffresControllerTest extends BaseCandidatureTest {

    private static final String AUCUN_RESULTAT = "Aucune offre ne correspond à votre recherche";
    private static final String AUCUNE_OFFRE_OUVERTE = "Aucune offre ouverte pour votre filière";

    @Autowired
    private FiliereRepository filieres;
    @Autowired
    private UtilisateurRepository utilisateurs;

    private static String lien(long idOffre) {
        return "href=\"/etudiant/offres/" + idOffre + "\"";
    }

    // T-US04-20 — CA-1
    @Test
    void afficheSeulementLesOffresPublieesDeSaFiliere() throws Exception {
        mockMvc.perform(get(LISTE).with(compte("etu.gi1")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("API de gestion de stock")))
                .andExpect(content().string(containsString("Tableau de suivi de production")))
                .andExpect(content().string(containsString("Portail de réservation de salles")))
                .andExpect(content().string(containsString("Supervision de capteurs")))
                .andExpect(content().string(containsString("Outil de gestion des tickets")))
                .andExpect(content().string(containsString("Tableau de bord qualité")))
                .andExpect(content().string(not(containsString("Refonte"))))
                .andExpect(content().string(not(containsString("Application mobile"))))
                .andExpect(content().string(not(containsString("Automatisation"))))
                .andExpect(content().string(not(containsString("Optimisation"))));
    }

    // T-US04-21 — CA-2
    @Test
    void filtreParMotCleEtRemplitLeChamp() throws Exception {
        mockMvc.perform(get(LISTE).param("motCle", "stock").with(compte("etu.gi1")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(lien(3))))
                .andExpect(content().string(not(containsString(lien(4)))))
                .andExpect(content().string(not(containsString(lien(7)))))
                .andExpect(content().string(not(containsString(lien(8)))))
                .andExpect(content().string(not(containsString(lien(9)))))
                .andExpect(content().string(not(containsString(lien(10)))))
                .andExpect(content().string(containsString("name=\"motCle\"")))
                .andExpect(content().string(containsString("value=\"stock\"")));
    }

    // T-US04-22 — CA-2
    @Test
    void filtreParLieuEtRemplitLeChamp() throws Exception {
        mockMvc.perform(get(LISTE).param("lieu", "tanger").with(compte("etu.gi1")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(lien(4))))
                .andExpect(content().string(containsString(lien(8))))
                .andExpect(content().string(not(containsString(lien(3)))))
                .andExpect(content().string(not(containsString(lien(7)))))
                .andExpect(content().string(not(containsString(lien(9)))))
                .andExpect(content().string(not(containsString(lien(10)))))
                .andExpect(content().string(containsString("name=\"lieu\"")))
                .andExpect(content().string(containsString("value=\"tanger\"")));
    }

    // T-US04-23 — CA-2
    @Test
    void filtreParMotCleEtLieu() throws Exception {
        mockMvc.perform(get(LISTE).param("motCle", "tableau").param("lieu", "Kénitra")
                        .with(compte("etu.gi1")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(lien(10))))
                .andExpect(content().string(not(containsString(lien(4)))))
                .andExpect(content().string(containsString("value=\"tableau\"")))
                .andExpect(content().string(containsString("value=\"Kénitra\"")));
    }

    // T-US04-24 — CA-2 (sans critère, toutes les offres)
    @Test
    void affichePartoutSansCritereAvecParametresVides() throws Exception {
        mockMvc.perform(get(LISTE).param("motCle", "").param("lieu", "").with(compte("etu.gi1")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(lien(3))))
                .andExpect(content().string(containsString(lien(4))))
                .andExpect(content().string(containsString(lien(7))))
                .andExpect(content().string(containsString(lien(8))))
                .andExpect(content().string(containsString(lien(9))))
                .andExpect(content().string(containsString(lien(10))))
                .andExpect(content().string(not(containsString(AUCUN_RESULTAT))));
    }

    // T-US04-25 — CA-2
    @Test
    void annonceAucunResultat() throws Exception {
        mockMvc.perform(get(LISTE).param("motCle", "zzz").with(compte("etu.gi1")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(AUCUN_RESULTAT)))
                .andExpect(content().string(not(containsString(AUCUNE_OFFRE_OUVERTE))));
    }

    // T-US04-26 — CA-1
    @Test
    void annonceQuAucuneOffreEstOuverte() throws Exception {
        Filiere sansOffre = filieres.save(new Filiere("SANS", "Filière sans offre"));
        utilisateurs.save(new Utilisateur("etu.sansoffre", "hash-factice-de-test", "Étudiant sans offre",
                Role.ETUDIANT, sansOffre, null));

        mockMvc.perform(get(LISTE).with(compte("etu.sansoffre")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(AUCUNE_OFFRE_OUVERTE)))
                .andExpect(content().string(not(containsString(AUCUN_RESULTAT))));
    }

    // T-US04-27 — CA-2
    @Test
    void afficheLeLieuEtUnLienVersLeDetail() throws Exception {
        mockMvc.perform(get(LISTE).with(compte("etu.gi1")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Casablanca")))
                .andExpect(content().string(containsString("Tanger")))
                .andExpect(content().string(containsString("Rabat")))
                .andExpect(content().string(containsString("Kénitra")))
                .andExpect(content().string(containsString(lien(3))))
                .andExpect(content().string(containsString(lien(10))));
    }

    // T-US04-28 — CA-2, ENF-01
    @Test
    void echappeLaSaisieReaffichee() throws Exception {
        mockMvc.perform(get(LISTE).param("motCle", "<script>alert(1)</script>").with(compte("etu.gi1")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("&lt;script&gt;alert(1)&lt;/script&gt;")))
                .andExpect(content().string(not(containsString("<script>alert(1)"))));
    }
}
