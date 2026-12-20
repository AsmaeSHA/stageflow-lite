package ma.ensa.stageflow.config;

import javax.sql.DataSource;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.DatabasePopulatorUtils;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Charge les données de démonstration fictives, seulement dans une base sans utilisateur. */
@Component
public class ChargeurDonneesDemo implements ApplicationRunner {

    private final UtilisateurRepository utilisateurs;
    private final DataSource source;

    public ChargeurDonneesDemo(UtilisateurRepository utilisateurs, DataSource source) {
        this.utilisateurs = utilisateurs;
        this.source = source;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        if (utilisateurs.count() > 0) {
            return;
        }
        ResourceDatabasePopulator script =
                new ResourceDatabasePopulator(new ClassPathResource("donnees-demo.sql"));
        script.setSqlScriptEncoding("UTF-8");
        DatabasePopulatorUtils.execute(script, source);
    }
}
