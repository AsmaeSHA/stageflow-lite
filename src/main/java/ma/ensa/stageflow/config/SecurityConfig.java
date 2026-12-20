package ma.ensa.stageflow.config;

import java.util.Map;
import ma.ensa.stageflow.application.UtilisateurConnecte;
import ma.ensa.stageflow.domaine.Role;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;

@Configuration
public class SecurityConfig {

    private static final Map<Role, String> ACCUEILS = Map.of(
            Role.ETUDIANT, "/etudiant/accueil",
            Role.TUTEUR, "/tuteur/accueil",
            Role.RESPONSABLE, "/responsable/accueil");

    @Bean
    public PasswordEncoder encodeurMotDePasse() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain chaineDeSecurite(HttpSecurity http) throws Exception {
        // Un échec de connexion ne doit ouvrir aucune session
        SimpleUrlAuthenticationFailureHandler echec =
                new SimpleUrlAuthenticationFailureHandler("/connexion?erreur");
        echec.setAllowSessionCreation(false);

        http.authorizeHttpRequests(acces -> acces
                        .requestMatchers("/connexion", "/acces-refuse", "/css/**").permitAll()
                        .requestMatchers("/etudiant/**").hasRole(Role.ETUDIANT.name())
                        .requestMatchers("/tuteur/**").hasRole(Role.TUTEUR.name())
                        .requestMatchers("/responsable/**").hasRole(Role.RESPONSABLE.name())
                        .anyRequest().authenticated())
                .formLogin(formulaire -> formulaire
                        .loginPage("/connexion")
                        .usernameParameter("identifiant")
                        .passwordParameter("motDePasse")
                        .successHandler(versLAccueilDuRole())
                        .failureHandler(echec))
                .logout(deconnexion -> deconnexion
                        .logoutUrl("/deconnexion")
                        .logoutSuccessUrl("/connexion?deconnexion"))
                .exceptionHandling(erreurs -> erreurs.accessDeniedPage("/acces-refuse"));
        return http.build();
    }

    private static AuthenticationSuccessHandler versLAccueilDuRole() {
        return (requete, reponse, authentification) -> {
            UtilisateurConnecte utilisateur = (UtilisateurConnecte) authentification.getPrincipal();
            reponse.sendRedirect(requete.getContextPath() + ACCUEILS.get(utilisateur.getRole()));
        };
    }
}
