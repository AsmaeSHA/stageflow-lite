package fr.stageflow.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccueilController {
    private final UtilisateurCourant courant;

    public AccueilController(UtilisateurCourant courant) {
        this.courant = courant;
    }

    @GetMapping("/")
    public String accueil() {
        return switch (courant.get().getRole()) {
            case ETUDIANT -> "redirect:/etudiant/offres";
            case TUTEUR -> "redirect:/tuteur/offres";
            case RESPONSABLE -> "redirect:/responsable/tableau-de-bord";
        };
    }

    @GetMapping("/connexion")
    public String connexion() {
        return "connexion";
    }

    @GetMapping("/acces-refuse")
    public String accesRefuse() {
        return "acces-refuse";
    }
}
