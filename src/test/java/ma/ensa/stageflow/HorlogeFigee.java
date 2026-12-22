package ma.ensa.stageflow;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Horloge figée des tests de date d'US-09, à importer explicitement. La date est volontairement passée : une offre
 * dont la date limite est ce jour-là n'est ouverte que si le code lit bien cette horloge.
 */
@TestConfiguration
public class HorlogeFigee {

    public static final LocalDate J = LocalDate.of(2020, 6, 15);

    @Bean
    @Primary
    Clock horlogeDeTest() {
        ZoneId zone = ZoneId.systemDefault();
        return Clock.fixed(J.atTime(12, 0).atZone(zone).toInstant(), zone);
    }
}
