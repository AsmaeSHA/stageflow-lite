package fr.stageflow.repository;

import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutOffre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface OffreRepository extends JpaRepository<Offre, Long> {
    List<Offre> findByEntrepriseIdOrderByIdDesc(Long entrepriseId);

    List<Offre> findByFiliereIdAndStatutInOrderByIdDesc(Long filiereId, Collection<StatutOffre> statuts);

    long countByFiliereIdAndStatut(Long filiereId, StatutOffre statut);

    @Query("""
            select o from Offre o
            where o.filiere.id = :filiereId and o.statut = fr.stageflow.domain.StatutOffre.PUBLIEE
              and (o.dateLimite is null or o.dateLimite >= :aujourdhui)
              and (:motCle = '' or lower(o.titre) like concat('%', :motCle, '%')
                   or lower(o.description) like concat('%', :motCle, '%'))
              and (:lieu = '' or lower(o.lieu) like concat('%', :lieu, '%'))
            order by o.id desc
            """)
    List<Offre> rechercherPubliees(@Param("filiereId") Long filiereId, @Param("motCle") String motCle,
                                   @Param("lieu") String lieu,
                                   @Param("aujourdhui") LocalDate aujourdhui);
}
