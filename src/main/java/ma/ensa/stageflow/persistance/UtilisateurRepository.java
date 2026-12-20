package ma.ensa.stageflow.persistance;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import ma.ensa.stageflow.domaine.Role;
import ma.ensa.stageflow.domaine.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByIdentifiant(String identifiant);

    /** Verrouille le compte jusqu'à la fin de la transaction : ses envois sont traités un par un. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Utilisateur> findAvecVerrouByIdentifiant(String identifiant);

    long countByFiliereIdAndRole(Long idFiliere, Role role);
}
