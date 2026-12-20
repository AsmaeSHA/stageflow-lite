package ma.ensa.stageflow.web;

import jakarta.validation.Valid;
import ma.ensa.stageflow.application.OffreIntrouvableException;
import ma.ensa.stageflow.application.ServiceCandidature;
import ma.ensa.stageflow.application.UtilisateurConnecte;
import ma.ensa.stageflow.domaine.RegleMetierException;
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
        return "redirect:/etudiant/candidatures";
    }

    @GetMapping("/etudiant/candidatures")
    public String mesCandidatures(@AuthenticationPrincipal UtilisateurConnecte utilisateur, Model modele) {
        modele.addAttribute("candidatures", service.mesCandidatures(utilisateur.getUsername()));
        return "etudiant/candidatures";
    }

    @ExceptionHandler(OffreIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String offreIntrouvable() {
        return "error";
    }
}
