package ma.ensa.stageflow.web;

import ma.ensa.stageflow.application.UtilisateurConnecte;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccueilController {

    // Un visiteur est renvoyé vers la connexion par Spring Security avant d'arriver ici
    @GetMapping("/")
    public String racine(@AuthenticationPrincipal UtilisateurConnecte utilisateur) {
        return "redirect:" + Accueils.pour(utilisateur.getRole());
    }

    @GetMapping("/etudiant/accueil")
    public String accueilEtudiant(@AuthenticationPrincipal UtilisateurConnecte utilisateur, Model modele) {
        return accueil("etudiant/accueil", utilisateur, modele);
    }

    @GetMapping("/tuteur/accueil")
    public String accueilTuteur(@AuthenticationPrincipal UtilisateurConnecte utilisateur, Model modele) {
        return accueil("tuteur/accueil", utilisateur, modele);
    }

    @GetMapping("/responsable/accueil")
    public String accueilResponsable(@AuthenticationPrincipal UtilisateurConnecte utilisateur, Model modele) {
        return accueil("responsable/accueil", utilisateur, modele);
    }

    private static String accueil(String vue, UtilisateurConnecte utilisateur, Model modele) {
        modele.addAttribute("nomAffiche", utilisateur.getNomAffiche());
        return vue;
    }
}
