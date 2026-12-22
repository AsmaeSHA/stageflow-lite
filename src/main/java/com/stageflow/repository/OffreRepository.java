package com.stageflow.repository;

import com.stageflow.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OffreRepository extends JpaRepository<Offre, Long> {
    List<Offre> findByEntrepriseOrderByIdDesc(Entreprise entreprise);

    List<Offre> findByFiliereAndStatutNotOrderByIdDesc(Filiere filiere, StatutOffre statut);

    long countByFiliereAndStatut(Filiere filiere, StatutOffre statut);

    @Query("""
        select o from Offre o
        where o.filiere = :filiere and o.statut = com.stageflow.domain.StatutOffre.PUBLIEE
          and (lower(o.titre) like lower(concat('%', :q, '%'))
               or lower(o.description) like lower(concat('%', :q, '%')))
          and (o.dateLimite is null or o.dateLimite >= :today)
          and lower(o.lieu) like lower(concat('%', :lieu, '%'))
        order by o.id desc
        """)
    List<Offre> rechercherPubliees(@Param("filiere") Filiere filiere, @Param("q") String q, @Param("lieu") String lieu,
                                  @Param("today") java.time.LocalDate today);
}
