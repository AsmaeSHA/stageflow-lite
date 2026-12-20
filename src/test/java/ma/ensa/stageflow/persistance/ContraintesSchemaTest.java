package ma.ensa.stageflow.persistance;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ContraintesSchemaTest {

    @Autowired
    private JdbcTemplate jdbc;

    // T-US01-26 — EF-06
    @Test
    void refuseUneSecondeCandidatureALaMemeOffre() {
        // Identifiant technique libre : seule l'unicité (étudiant, offre) peut être violée
        assertThatThrownBy(() -> jdbc.update("""
                insert into candidature (id, etudiant_id, offre_id, lettre_motivation, statut)
                select 9999, etudiant_id, offre_id, 'Seconde candidature', 'SOUMISE'
                from candidature fetch first 1 rows only
                """))
                .isInstanceOf(DuplicateKeyException.class);
    }

    // T-US01-27 — EF-01
    @Test
    void refuseUnIdentifiantEnDouble() {
        assertThatThrownBy(() -> jdbc.update("""
                insert into utilisateur (id, identifiant, mot_de_passe_hash, nom_affiche, role,
                                         filiere_id, entreprise_id)
                select 9999, identifiant, mot_de_passe_hash, nom_affiche, role, filiere_id, entreprise_id
                from utilisateur where identifiant = 'etu.gi1'
                """))
                .isInstanceOf(DuplicateKeyException.class);
    }
}
