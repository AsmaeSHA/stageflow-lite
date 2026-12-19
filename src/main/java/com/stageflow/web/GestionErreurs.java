package com.stageflow.web;

import com.stageflow.service.RegleMetierException;
import com.stageflow.service.RessourceIntrouvableException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

@ControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(RessourceIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String introuvable(RessourceIntrouvableException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error/404";
    }

    /** Règle métier violée : retour à la page précédente avec un message. */
    @ExceptionHandler(RegleMetierException.class)
    public String regleMetier(RegleMetierException e, HttpServletRequest request, RedirectAttributes redirect) {
        redirect.addFlashAttribute("erreur", e.getMessage());
        return "redirect:" + retour(request);
    }

    private static String retour(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        if (referer != null) {
            int i = referer.indexOf("://");
            int slash = i < 0 ? -1 : referer.indexOf('/', i + 3);
            if (slash > 0) {
                String chemin = referer.substring(slash);
                if (!chemin.startsWith("//") && !chemin.contains("\\")) return chemin;
            }
        }
        return "/";
    }
}
