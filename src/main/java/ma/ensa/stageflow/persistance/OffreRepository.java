package ma.ensa.stageflow.persistance;

import java.util.List;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.StatutOffre;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OffreRepository extends JpaRepository<Offre, Long> {
    List<Offre> findByEntrepriseIdOrderByIdDesc(Long idEntreprise);

    List<Offre> findByFiliereCibleeIdAndStatutOrderById(Long idFiliere, StatutOffre statut);
}