package fr.stageflow.repository;

import fr.stageflow.domain.HistoriqueStatut;
import fr.stageflow.domain.HistoriqueStatut.TypeObjet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoriqueStatutRepository extends JpaRepository<HistoriqueStatut, Long> {
    List<HistoriqueStatut> findByTypeObjetAndObjetIdOrderByIdAsc(TypeObjet typeObjet, Long objetId);
}
