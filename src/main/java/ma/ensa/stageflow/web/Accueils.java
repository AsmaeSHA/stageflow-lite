package ma.ensa.stageflow.web;

import java.util.Map;
import ma.ensa.stageflow.domaine.Role;

/** Page d'accueil de chaque rôle. */
public final class Accueils {

    private static final Map<Role, String> PAR_ROLE = Map.of(
            Role.ETUDIANT, "/etudiant/accueil",
            Role.TUTEUR, "/tuteur/accueil",
            Role.RESPONSABLE, "/responsable/accueil");

    private Accueils() {
    }

    public static String pour(Role role) {
        return PAR_ROLE.get(role);
    }
}
