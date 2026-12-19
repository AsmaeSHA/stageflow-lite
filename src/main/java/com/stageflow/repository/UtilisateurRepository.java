package com.stageflow.repository;

import com.stageflow.domain.Filiere;
import com.stageflow.domain.Role;
import com.stageflow.domain.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByIdentifiant(String identifiant);

    long countByRoleAndFiliere(Role role, Filiere filiere);
}
