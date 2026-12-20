package ma.ensa.stageflow.persistance;

import ma.ensa.stageflow.domaine.HistoriqueStatut;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistoriqueStatutRepository extends JpaRepository<HistoriqueStatut, Long> {}
