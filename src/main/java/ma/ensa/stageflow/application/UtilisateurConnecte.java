package ma.ensa.stageflow.application;

import java.util.Collection;
import java.util.List;
import ma.ensa.stageflow.domaine.Role;
import ma.ensa.stageflow.domaine.Utilisateur;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** Utilisateur de la session : une copie des données utiles, sans entité JPA. */
public final class UtilisateurConnecte implements UserDetails {

    private static final long serialVersionUID = 1L;

    private final String identifiant;
    private final String motDePasseHash;
    private final String nomAffiche;
    private final Role role;

    UtilisateurConnecte(Utilisateur utilisateur) {
        this.identifiant = utilisateur.getIdentifiant();
        this.motDePasseHash = utilisateur.getMotDePasseHash();
        this.nomAffiche = utilisateur.getNomAffiche();
        this.role = utilisateur.getRole();
    }

    @Override
    public String getUsername() {
        return identifiant;
    }

    @Override
    public String getPassword() {
        return motDePasseHash;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    public String getNomAffiche() {
        return nomAffiche;
    }

    public Role getRole() {
        return role;
    }
}
