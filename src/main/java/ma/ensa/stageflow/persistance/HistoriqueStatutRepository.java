package ma.ensa.stageflow.persistance;

import java.util.Optional;
import ma.ensa.stageflow.domaine.HistoriqueStatut;
import ma.ensa.stageflow.domaine.TypeObjet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistoriqueStatutRepository extends JpaRepository<HistoriqueStatut, Long> {
    Optional<HistoriqueStatut> findFirstByObjetTypeAndObjetIdAndMotifIsNotNullOrderByDateHeureDesc(
            TypeObjet objetType, Long objetId);
}
