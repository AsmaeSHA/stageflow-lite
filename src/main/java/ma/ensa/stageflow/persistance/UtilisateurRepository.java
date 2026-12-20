package ma.ensa.stageflow.persistance;

import java.util.Optional;
import ma.ensa.stageflow.domaine.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByIdentifiant(String identifiant);
}
