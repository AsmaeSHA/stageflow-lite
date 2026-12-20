package ma.ensa.stageflow.persistance;

import java.util.List;
import ma.ensa.stageflow.domaine.Candidature;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {
    List<Candidature> findByEtudiantIdOrderById(Long idEtudiant);

    List<Candidature> findByOffreEntrepriseIdOrderById(Long idEntreprise);
}
