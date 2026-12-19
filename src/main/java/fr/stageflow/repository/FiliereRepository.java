package fr.stageflow.repository;

import fr.stageflow.domain.Filiere;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FiliereRepository extends JpaRepository<Filiere, Long> {
}
