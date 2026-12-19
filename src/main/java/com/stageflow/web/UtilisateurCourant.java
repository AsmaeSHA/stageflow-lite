package com.stageflow.web;

import com.stageflow.config.UtilisateurPrincipal;
import com.stageflow.domain.Utilisateur;
import com.stageflow.repository.UtilisateurRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Recharge l'utilisateur connecté depuis la base à chaque requête. */
@Component
public class UtilisateurCourant {
    private final UtilisateurRepository utilisateurs;

    public UtilisateurCourant(UtilisateurRepository utilisateurs) { this.utilisateurs = utilisateurs; }

    public Utilisateur get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UtilisateurPrincipal p)) {
            throw new AccessDeniedException("Non authentifié");
        }
        return utilisateurs.findById(p.getId()).orElseThrow(() -> new AccessDeniedException("Compte inconnu"));
    }
}
