package com.stageflow.config;

import com.stageflow.domain.Utilisateur;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

public class UtilisateurPrincipal extends User {
    private final Long id;
    private final String nomComplet;
    private final String libelleRole;

    public UtilisateurPrincipal(Utilisateur u) {
        super(u.getIdentifiant(), u.getMotDePasseHash(), AuthorityUtils.createAuthorityList("ROLE_" + u.getRole().name()));
        this.id = u.getId();
        this.nomComplet = u.getNomComplet();
        this.libelleRole = u.getRole().getLibelle();
    }

    public Long getId() { return id; }
    public String getNomComplet() { return nomComplet; }
    public String getLibelleRole() { return libelleRole; }
}
