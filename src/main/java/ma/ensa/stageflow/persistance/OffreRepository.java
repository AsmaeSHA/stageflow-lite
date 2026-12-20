package ma.ensa.stageflow.persistance;

import ma.ensa.stageflow.domaine.Offre;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OffreRepository extends JpaRepository<Offre, Long> {}
