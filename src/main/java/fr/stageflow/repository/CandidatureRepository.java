package fr.stageflow.repository;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.StatutCandidature;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {
    List<Candidature> findByEtudiantIdOrderByIdDesc(Long etudiantId);

    List<Candidature> findByOffreIdOrderByIdAsc(Long offreId);

    List<Candidature> findByOffreEntrepriseIdOrderByIdDesc(Long entrepriseId);

    boolean existsByOffreIdAndEtudiantId(Long offreId, Long etudiantId);

    long countByEtudiantIdAndStatutIn(Long etudiantId, Collection<StatutCandidature> statuts);

    List<Candidature> findByEtudiantIdAndStatutIn(Long etudiantId, Collection<StatutCandidature> statuts);

    boolean existsByEtudiantIdAndStatut(Long etudiantId, StatutCandidature statut);

    long countByOffreFiliereId(Long filiereId);

    long countByOffreFiliereIdAndStatut(Long filiereId, StatutCandidature statut);

    long countByStatutAndEtudiantFiliereId(StatutCandidature statut, Long filiereId);
}
