package ma.ensa.stageflow.web;

import jakarta.validation.Valid;
import ma.ensa.stageflow.application.OffreIntrouvableException;
import ma.ensa.stageflow.application.ServiceValidationOffre;
import ma.ensa.stageflow.application.UtilisateurConnecte;
import ma.ensa.stageflow.domaine.RegleMetierException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ValidationOffreController {

    private static final String REDIRECTION_LISTE = "redirect:/responsable/offres";
    private static final String VUE_DETAIL = "responsable/offre";

    private final ServiceValidationOffre service;

    public ValidationOffreController(ServiceValidationOffre service) {
        this.service = service;
    }

    @GetMapping("/responsable/offres")
    public String liste(@AuthenticationPrincipal UtilisateurConnecte utilisateur, Model modele) {
        modele.addAttribute("offres", service.lister(utilisateur.getUsername()));
        return "responsable/offres";
    }

    @GetMapping("/responsable/offres/{id}")
    public String detail(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                         Model modele) {
        modele.addAttribute("offre", service.consulter(id, utilisateur.getUsername()));
        modele.addAttribute("refus", new FormulaireRefus());
        return VUE_DETAIL;
    }

    @PostMapping("/responsable/offres/{id}/publication")
    public String publier(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                          RedirectAttributes redirection) {
        return executer(id, () -> service.publier(id, utilisateur.getUsername()), "Offre publiée.", redirection);
    }

    @PostMapping("/responsable/offres/{id}/refus")
    public String refuser(@PathVariable Long id, @Valid @ModelAttribute("refus") FormulaireRefus refus,
                          BindingResult erreurs, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                          Model modele, RedirectAttributes redirection) {
        if (erreurs.hasErrors()) {
            // La consultation vérifie la filière avant de réafficher l'offre
            modele.addAttribute("offre", service.consulter(id, utilisateur.getUsername()));
            return VUE_DETAIL;
        }
        return executer(id, () -> service.refuser(id, refus.getMotif(), utilisateur.getUsername()),
                "Offre refusée : elle revient en brouillon.", redirection);
    }

    @ExceptionHandler(OffreIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String offreIntrouvable() {
        return "error";
    }

    private static String executer(Long id, Runnable action, String confirmation, RedirectAttributes redirection) {
        try {
            action.run();
        } catch (RegleMetierException e) {
            return retourAuDetail(id, e.getMessage(), redirection);
        } catch (OptimisticLockingFailureException e) {
            return retourAuDetail(id, "L'offre a été modifiée entre-temps : vérifiez son statut.", redirection);
        }
        redirection.addFlashAttribute("confirmation", confirmation);
        return REDIRECTION_LISTE;
    }

    private static String retourAuDetail(Long id, String erreur, RedirectAttributes redirection) {
        redirection.addFlashAttribute("erreur", erreur);
        return REDIRECTION_LISTE + "/" + id;
    }
}
