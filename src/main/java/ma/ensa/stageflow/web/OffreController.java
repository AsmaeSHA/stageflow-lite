package ma.ensa.stageflow.web;

import jakarta.validation.Valid;
import ma.ensa.stageflow.application.OffreIntrouvableException;
import ma.ensa.stageflow.application.OffreService;
import ma.ensa.stageflow.application.OffreVue;
import ma.ensa.stageflow.application.UtilisateurConnecte;
import ma.ensa.stageflow.domaine.RegleMetierException;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tuteur/offres")
public class OffreController {

    private static final String BASE = "/tuteur/offres";
    private static final String VUE_FORMULAIRE = "tuteur/offre-form";
    private static final String VUE_DETAIL = "tuteur/offre-detail";

    private final OffreService service;

    public OffreController(OffreService service) {
        this.service = service;
    }

    @GetMapping
    public String liste(@AuthenticationPrincipal UtilisateurConnecte utilisateur, Model modele) {
        modele.addAttribute("offres", service.lister(utilisateur.getUsername()));
        return "tuteur/offres";
    }

    @GetMapping("/nouvelle")
    public String nouvelle(Model modele) {
        return formulaire(modele, new OffreForm(), "Créer une offre", BASE);
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("offre") OffreForm formulaire, BindingResult erreurs,
                        @AuthenticationPrincipal UtilisateurConnecte utilisateur, Model modele,
                        RedirectAttributes redirection) {
        if (erreurs.hasErrors()) {
            return formulaire(modele, "Créer une offre", BASE);
        }
        try {
            OffreVue offre = service.creer(formulaire.getTitre(), formulaire.getDescription(),
                    formulaire.getIdFiliere(), formulaire.getDureeSemaines(), formulaire.getLieu(),
                    formulaire.getNombrePostes(), utilisateur.getUsername());
            redirection.addFlashAttribute("confirmation", "Offre créée en brouillon.");
            return "redirect:" + BASE + "/" + offre.id();
        } catch (RegleMetierException e) {
            modele.addAttribute("erreur", e.getMessage());
            return formulaire(modele, "Créer une offre", BASE);
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                         Model modele) {
        modele.addAttribute("offre", service.consulter(id, utilisateur.getUsername()));
        return VUE_DETAIL;
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                           Model modele, RedirectAttributes redirection) {
        OffreVue offre = service.consulter(id, utilisateur.getUsername());
        if (!offre.estBrouillon()) {
            redirection.addFlashAttribute("erreur", "Seule une offre en brouillon peut être modifiée.");
            return "redirect:" + BASE + "/" + id;
        }
        return formulaire(modele, OffreForm.de(offre), "Modifier l'offre", BASE + "/" + id + "/modifier");
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("offre") OffreForm formulaire,
                           BindingResult erreurs, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                           Model modele, RedirectAttributes redirection) {
        String action = BASE + "/" + id + "/modifier";
        if (erreurs.hasErrors()) {
            // La consultation vérifie l'appartenance avant de réafficher le formulaire
            service.consulter(id, utilisateur.getUsername());
            return formulaire(modele, "Modifier l'offre", action);
        }
        try {
            service.modifier(id, formulaire.getTitre(), formulaire.getDescription(), formulaire.getIdFiliere(),
                    formulaire.getDureeSemaines(), formulaire.getLieu(), formulaire.getNombrePostes(),
                    utilisateur.getUsername());
            redirection.addFlashAttribute("confirmation", "Offre modifiée.");
            return "redirect:" + BASE + "/" + id;
        } catch (RegleMetierException e) {
            modele.addAttribute("erreur", e.getMessage());
            return formulaire(modele, "Modifier l'offre", action);
        }
    }

    @PostMapping("/{id}/soumettre")
    public String soumettre(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
                            Model modele, RedirectAttributes redirection) {
        try {
            service.soumettre(id, utilisateur.getUsername());
        } catch (RegleMetierException e) {
            modele.addAttribute("erreur", e.getMessage());
            modele.addAttribute("offre", service.consulter(id, utilisateur.getUsername()));
            return VUE_DETAIL;
        }
        redirection.addFlashAttribute("confirmation", "Offre soumise au responsable de la filière.");
        return "redirect:" + BASE + "/" + id;
    }

    @ExceptionHandler(OffreIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String offreIntrouvable() {
        return "error";
    }

    private String formulaire(Model modele, OffreForm formulaire, String titre, String action) {
        modele.addAttribute("offre", formulaire);
        return formulaire(modele, titre, action);
    }

    private String formulaire(Model modele, String titre, String action) {
        modele.addAttribute("filieres", service.filieresDisponibles());
        modele.addAttribute("titrePage", titre);
        modele.addAttribute("action", action);
        return VUE_FORMULAIRE;
    }
}
