package ma.ensa.stageflow.web;

import ma.ensa.stageflow.application.FiliereIntrouvableException;
import ma.ensa.stageflow.application.ServiceTableauDeBord;
import ma.ensa.stageflow.application.UtilisateurConnecte;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;

@Controller
public class TableauDeBordController {

    private final ServiceTableauDeBord service;

    public TableauDeBordController(ServiceTableauDeBord service) {
        this.service = service;
    }

    @GetMapping("/responsable/tableau-de-bord")
    public String versMaFiliere(@AuthenticationPrincipal UtilisateurConnecte utilisateur) {
        return "redirect:/responsable/filieres/" + service.idFiliereDe(utilisateur.getUsername())
                + "/tableau-de-bord";
    }

    @GetMapping("/responsable/filieres/{idFiliere}/tableau-de-bord")
    public String tableauDeBord(@PathVariable Long idFiliere,
                                @AuthenticationPrincipal UtilisateurConnecte utilisateur, Model modele) {
        modele.addAttribute("tableau", service.consulter(idFiliere, utilisateur.getUsername()));
        return "responsable/tableau-de-bord";
    }

    @ExceptionHandler(FiliereIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String filiereIntrouvable() {
        return "error";
    }
}
