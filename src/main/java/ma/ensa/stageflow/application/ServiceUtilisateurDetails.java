package ma.ensa.stageflow.application;

import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServiceUtilisateurDetails implements UserDetailsService {

    private final UtilisateurRepository utilisateurs;

    public ServiceUtilisateurDetails(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String identifiant) {
        return utilisateurs.findByIdentifiant(identifiant)
                .map(UtilisateurConnecte::new)
                .orElseThrow(() -> new UsernameNotFoundException("Identifiant inconnu"));
    }
}
