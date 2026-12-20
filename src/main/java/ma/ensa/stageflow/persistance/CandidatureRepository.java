package ma.ensa.stageflow.persistance;

import java.util.List;
import ma.ensa.stageflow.domaine.Candidature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {
    List<Candidature> findByEtudiantIdOrderById(Long idEtudiant);

    List<Candidature> findByOffreEntrepriseIdOrderById(Long idEntreprise);

    /** Nombre de candidatures reçues par les offres d'une filière, par statut. */
    @Query("""
            select c.statut, count(c) from Candidature c
            where c.offre.filiereCiblee.id = :idFiliere
            group by c.statut
            """)
    List<Object[]> compterParStatutPourFiliere(@Param("idFiliere") Long idFiliere);

    /** Étudiants distincts de la filière ayant une candidature acceptée, quelle que soit la filière de l'offre. */
    @Query("""
            select count(distinct c.etudiant.id) from Candidature c
            where c.etudiant.filiere.id = :idFiliere
              and c.statut = ma.ensa.stageflow.domaine.StatutCandidature.ACCEPTEE
            """)
    long compterEtudiantsAyantAccepte(@Param("idFiliere") Long idFiliere);
}
