package ma.ensa.stageflow.web;

import ma.ensa.stageflow.application.CandidatureIntrouvableException;
import ma.ensa.stageflow.application.ServiceTraitementCandidature;
import ma.ensa.stageflow.application.UtilisateurConnecte;
import ma.ensa.stageflow.domaine.RegleMetierException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TraitementCandidatureController {

    private static final String REDIRECTION_CANDIDATURES = "redirect:/tuteur/candidatures/";

    private final ServiceTraitementCandidature service;

    public TraitementCandidatureController(ServiceTraitementCandidature service) {
        this.service = service;
    }

    @GetMapping("/tuteur/candidatures")
    public String liste(@AuthenticationPrincipal UtilisateurConnecte utilisateur, Model modele) {
        modele.addAttribute("candidatures", service.lister(utilisateur.getUsername()));
        return "tuteur/candidatures";
    }

    @GetMapping("/tuteur/candidatures/{id}")
    public String detail(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                         Model modele) {
        modele.addAttribute("candidature", service.consulter(id, utilisateur.getUsername()));
        return "tuteur/candidature";
    }

    @PostMapping("/tuteur/candidatures/{id}/etude")
    public String mettreEnEtude(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                                RedirectAttributes redirection) {
        return executer(id, () -> service.mettreEnEtude(id, utilisateur.getUsername()),
                "Candidature mise en étude.", redirection);
    }

    @PostMapping("/tuteur/candidatures/{id}/retenue")
    public String retenir(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                          RedirectAttributes redirection) {
        return executer(id, () -> service.retenir(id, utilisateur.getUsername()),
                "Candidature retenue.", redirection);
    }

    @PostMapping("/tuteur/candidatures/{id}/refus")
    public String refuser(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                          RedirectAttributes redirection) {
        return executer(id, () -> service.refuser(id, utilisateur.getUsername()),
                "Candidature refusée.", redirection);
    }

    @ExceptionHandler(CandidatureIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String candidatureIntrouvable() {
        return "error";
    }

    private static String executer(Long id, Runnable action, String confirmation, RedirectAttributes redirection) {
        try {
            action.run();
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
            return REDIRECTION_CANDIDATURES + id;
        }
        redirection.addFlashAttribute("confirmation", confirmation);
        return REDIRECTION_CANDIDATURES + id;
    }
}
