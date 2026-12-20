package ma.ensa.stageflow.persistance;

import ma.ensa.stageflow.domaine.Filiere;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FiliereRepository extends JpaRepository<Filiere, Long> {}
