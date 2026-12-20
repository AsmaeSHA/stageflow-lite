package ma.ensa.stageflow.persistance;

import ma.ensa.stageflow.domaine.Entreprise;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {}
