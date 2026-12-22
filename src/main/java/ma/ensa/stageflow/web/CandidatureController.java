package ma.ensa.stageflow.web;

import jakarta.validation.Valid;
import ma.ensa.stageflow.application.CandidatureIntrouvableException;
import ma.ensa.stageflow.application.DateLimiteDepasseeException;
import ma.ensa.stageflow.application.OffreIntrouvableException;
import ma.ensa.stageflow.application.ServiceCandidature;
import ma.ensa.stageflow.application.UtilisateurConnecte;
import ma.ensa.stageflow.domaine.RegleMetierException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CandidatureController {

    private static final String VUE_DETAIL = "etudiant/offre";
    private static final String REDIRECTION_CANDIDATURES = "redirect:/etudiant/candidatures";

    private final ServiceCandidature service;

    public CandidatureController(ServiceCandidature service) {
        this.service = service;
    }

    @GetMapping("/etudiant/offres")
    public String offres(@RequestParam(required = false) String motCle,
                         @RequestParam(required = false) String lieu,
                         @AuthenticationPrincipal UtilisateurConnecte utilisateur, Model modele) {
        modele.addAttribute("offres", service.listerOffres(utilisateur.getUsername(), motCle, lieu));
        modele.addAttribute("motCle", motCle);
        modele.addAttribute("lieu", lieu);
        modele.addAttribute("recherche", StringUtils.hasText(motCle) || StringUtils.hasText(lieu));
        return "etudiant/offres";
    }

    @GetMapping("/etudiant/offres/{id}")
    public String detail(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                         Model modele) {
        modele.addAttribute("offre", service.consulter(id, utilisateur.getUsername()));
        modele.addAttribute("candidature", new FormulaireCandidature());
        return VUE_DETAIL;
    }

    @PostMapping("/etudiant/offres/{id}/candidature")
    public String candidater(@PathVariable Long id,
                             @Valid @ModelAttribute("candidature") FormulaireCandidature formulaire,
                             BindingResult erreurs, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                             Model modele, RedirectAttributes redirection) {
        if (erreurs.hasErrors()) {
            // La consultation vérifie l'accès avant de réafficher l'offre
            modele.addAttribute("offre", service.consulter(id, utilisateur.getUsername()));
            return VUE_DETAIL;
        }
        try {
            service.candidater(id, formulaire.getLettreMotivation(), utilisateur.getUsername());
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/etudiant/offres/" + id;
        }
        redirection.addFlashAttribute("confirmation", "Candidature envoyée.");
        return REDIRECTION_CANDIDATURES;
    }

    @GetMapping("/etudiant/candidatures")
    public String mesCandidatures(@AuthenticationPrincipal UtilisateurConnecte utilisateur, Model modele) {
        modele.addAttribute("candidatures", service.mesCandidatures(utilisateur.getUsername()));
        return "etudiant/candidatures";
    }

    @GetMapping("/etudiant/candidatures/{id}")
    public String candidature(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                              Model modele) {
        modele.addAttribute("candidature", service.consulterCandidature(id, utilisateur.getUsername()));
        return "etudiant/candidature";
    }

    @PostMapping("/etudiant/candidatures/{id}/acceptation")
    public String accepter(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                           RedirectAttributes redirection) {
        return executer(id, () -> service.accepter(id, utilisateur.getUsername()), "Candidature acceptée.",
                redirection);
    }

    @PostMapping("/etudiant/candidatures/{id}/retrait")
    public String retirer(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                          RedirectAttributes redirection) {
        return executer(id, () -> service.retirer(id, utilisateur.getUsername()), "Candidature retirée.",
                redirection);
    }

    @ExceptionHandler({OffreIntrouvableException.class, CandidatureIntrouvableException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String introuvable() {
        return "error";
    }

    /** Même page que les autres refus, avec le motif (Q-26). */
    @ExceptionHandler(DateLimiteDepasseeException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String dateLimiteDepassee(DateLimiteDepasseeException exception, Model modele) {
        modele.addAttribute("message", exception.getMessage());
        return "acces-refuse";
    }

    private static String executer(Long id, Runnable action, String confirmation, RedirectAttributes redirection) {
        try {
            action.run();
        } catch (RegleMetierException e) {
            return retourALaCandidature(id, e.getMessage(), redirection);
        } catch (OptimisticLockingFailureException e) {
            return retourALaCandidature(id, "L'offre a été modifiée entre-temps : réessayez.", redirection);
        }
        redirection.addFlashAttribute("confirmation", confirmation);
        return REDIRECTION_CANDIDATURES;
    }

    private static String retourALaCandidature(Long id, String erreur, RedirectAttributes redirection) {
        redirection.addFlashAttribute("erreur", erreur);
        return REDIRECTION_CANDIDATURES + "/" + id;
    }
}
