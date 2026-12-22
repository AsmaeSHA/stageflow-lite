package ma.ensa.stageflow.persistance;

import java.time.LocalDate;
import java.util.List;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.StatutOffre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OffreRepository extends JpaRepository<Offre, Long> {
    List<Offre> findByEntrepriseIdOrderByIdDesc(Long idEntreprise);

    List<Offre> findByFiliereCibleeIdAndStatutOrderById(Long idFiliere, StatutOffre statut);

    /**
     * Offres publiées d'une filière dont le titre ou la description correspond au motif de mot-clé
     * et dont le lieu correspond au motif de lieu, sans celles dont la date limite précède {@code aujourdhui}.
     * Les motifs sont des motifs LIKE, avec la barre oblique inverse comme échappement.
     */
    @Query("""
            select o from Offre o
            where o.filiereCiblee.id = :idFiliere
              and o.statut = ma.ensa.stageflow.domaine.StatutOffre.PUBLIEE
              and (lower(o.titre) like lower(:motCle) escape '\\'
                   or lower(o.description) like lower(:motCle) escape '\\')
              and lower(o.lieu) like lower(:lieu) escape '\\'
              and (o.dateLimiteCandidature is null or o.dateLimiteCandidature >= :aujourdhui)
            order by o.id
            """)
    List<Offre> rechercherPubliees(@Param("idFiliere") Long idFiliere, @Param("motCle") String motCle,
                                   @Param("lieu") String lieu, @Param("aujourdhui") LocalDate aujourdhui);

    /** Nombre d'offres d'une filière par statut ; un statut sans offre est absent du résultat. */
    @Query("""
            select o.statut, count(o) from Offre o
            where o.filiereCiblee.id = :idFiliere
            group by o.statut
            """)
    List<Object[]> compterParStatut(@Param("idFiliere") Long idFiliere);
}
