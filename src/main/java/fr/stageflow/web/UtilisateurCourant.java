package fr.stageflow.web;

import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.UtilisateurRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Recharge à chaque requête l'utilisateur authentifié depuis la base. */
@Component
public class UtilisateurCourant {
    private final UtilisateurRepository utilisateurs;

    public UtilisateurCourant(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    public Utilisateur get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AccessDeniedException("Non authentifié");
        }
        return utilisateurs.findByIdentifiant(auth.getName())
                .orElseThrow(() -> new AccessDeniedException("Utilisateur inconnu"));
    }
}
