package fr.stageflow.web;

import fr.stageflow.service.RegleMetierException;
import fr.stageflow.service.RessourceIntrouvableException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;

@ControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String accesRefuse() {
        return "acces-refuse";
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String introuvable(RessourceIntrouvableException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "introuvable";
    }

    /** Une règle de gestion est violée : retour à la page d'origine avec un message d'erreur. */
    @ExceptionHandler(RegleMetierException.class)
    public String regleMetier(RegleMetierException e, HttpServletRequest request, RedirectAttributes redirect) {
        redirect.addFlashAttribute("erreur", e.getMessage());
        return "redirect:" + cheminDeRetour(request);
    }

    static String cheminDeRetour(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        if (referer != null) {
            try {
                URI uri = URI.create(referer);
                if (uri.getPath() != null && uri.getPath().startsWith("/") && !uri.getPath().startsWith("//")) {
                    return uri.getPath();
                }
            } catch (IllegalArgumentException ignored) {
                // Referer invalide : on retombe sur l'accueil
            }
        }
        return "/";
    }
}
