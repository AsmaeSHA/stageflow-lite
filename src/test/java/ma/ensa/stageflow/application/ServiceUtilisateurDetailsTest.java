package ma.ensa.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;
import ma.ensa.stageflow.domaine.Filiere;
import ma.ensa.stageflow.domaine.Role;
import ma.ensa.stageflow.domaine.Utilisateur;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@ExtendWith(MockitoExtension.class)
class ServiceUtilisateurDetailsTest {

    @Mock
    private UtilisateurRepository utilisateurs;

    @InjectMocks
    private ServiceUtilisateurDetails service;

    // T-US01-05 — CA-1
    @Test
    void chargeLIdentiteEtLeRole() {
        Utilisateur etudiant = new Utilisateur("compte.test", "empreinte", "Compte de test", Role.ETUDIANT,
                new Filiere("TEST", "Filière de test"), null);
        when(utilisateurs.findByIdentifiant("compte.test")).thenReturn(Optional.of(etudiant));

        UtilisateurConnecte connecte = (UtilisateurConnecte) service.loadUserByUsername("compte.test");

        assertThat(connecte.getUsername()).isEqualTo("compte.test");
        assertThat(connecte.getPassword()).isEqualTo("empreinte");
        assertThat(connecte.getNomAffiche()).isEqualTo("Compte de test");
        assertThat(connecte.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_ETUDIANT");
    }

    // T-US01-06 — CA-1
    @Test
    void refuseUnIdentifiantInconnu() {
        when(utilisateurs.findByIdentifiant("inconnu")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("inconnu"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
