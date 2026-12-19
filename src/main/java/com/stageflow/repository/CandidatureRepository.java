package com.stageflow.repository;

import com.stageflow.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {
    List<Candidature> findByEtudiantOrderByIdDesc(Utilisateur etudiant);

    List<Candidature> findByOffreOrderByIdAsc(Offre offre);

    boolean existsByOffreAndEtudiant(Offre offre, Utilisateur etudiant);

    long countByEtudiantAndStatutIn(Utilisateur etudiant, Collection<StatutCandidature> statuts);

    List<Candidature> findByEtudiantAndStatutIn(Utilisateur etudiant, Collection<StatutCandidature> statuts);

    boolean existsByEtudiantAndStatut(Utilisateur etudiant, StatutCandidature statut);

    long countByOffre_Filiere(Filiere filiere);

    @Query("select count(distinct c.etudiant) from Candidature c where c.statut = com.stageflow.domain.StatutCandidature.ACCEPTEE and c.etudiant.filiere = :filiere")
    long countEtudiantsPlaces(@Param("filiere") Filiere filiere);
}
