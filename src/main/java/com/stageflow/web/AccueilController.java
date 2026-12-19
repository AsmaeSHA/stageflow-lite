package com.stageflow.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccueilController {

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/")
    public String accueil(Authentication auth) {
        boolean tuteur = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TUTEUR"));
        boolean responsable = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_RESPONSABLE"));
        if (tuteur) return "redirect:/tuteur/offres";
        if (responsable) return "redirect:/responsable/dashboard";
        return "redirect:/etudiant/offres";
    }
}
