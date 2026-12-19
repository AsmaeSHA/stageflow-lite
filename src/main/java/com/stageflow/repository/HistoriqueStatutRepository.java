package com.stageflow.repository;

import com.stageflow.domain.HistoriqueStatut;
import com.stageflow.domain.TypeEntite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoriqueStatutRepository extends JpaRepository<HistoriqueStatut, Long> {
    List<HistoriqueStatut> findByTypeEntiteAndEntiteIdOrderByIdAsc(TypeEntite type, Long entiteId);
}
