package fr.stageflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** Les droits sont vérifiés côté serveur sur chaque requête (ENF-01). */
@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/connexion", "/acces-refuse", "/error").permitAll()
                .requestMatchers("/etudiant/**").hasRole("ETUDIANT")
                .requestMatchers("/tuteur/**").hasRole("TUTEUR")
                .requestMatchers("/responsable/**").hasRole("RESPONSABLE")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/connexion")
                .loginProcessingUrl("/connexion")
                .defaultSuccessUrl("/", true)
                .failureUrl("/connexion?erreur"))
            .logout(logout -> logout
                .logoutUrl("/deconnexion")
                .logoutSuccessUrl("/connexion?deconnecte"))
            .exceptionHandling(ex -> ex.accessDeniedPage("/acces-refuse"));
        return http.build();
    }
}
