package ma.ensa.stageflow.application;

import ma.ensa.stageflow.domaine.Filiere;

/** Vue en lecture seule d'une filière, pour la liste déroulante du formulaire d'offre. */
public record FiliereVue(Long id, String code, String nom) {

    static FiliereVue de(Filiere filiere) {
        return new FiliereVue(filiere.getId(), filiere.getCode(), filiere.getNom());
    }
}
