package com.stageflow.service;

import com.stageflow.domain.*;
import com.stageflow.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class TableauDeBordService {
    private final OffreRepository offres;
    private final CandidatureRepository candidatures;
    private final UtilisateurRepository utilisateurs;

    public TableauDeBordService(OffreRepository offres, CandidatureRepository candidatures, UtilisateurRepository utilisateurs) {
        this.offres = offres;
        this.candidatures = candidatures;
        this.utilisateurs = utilisateurs;
    }

    public TableauDeBord pour(Utilisateur responsable) {
        OffreService.exigerRole(responsable, Role.RESPONSABLE);
        Filiere f = responsable.getFiliere();
        Map<StatutOffre, Long> parStatut = new EnumMap<>(StatutOffre.class);
        for (StatutOffre s : StatutOffre.values()) parStatut.put(s, offres.countByFiliereAndStatut(f, s));
        return new TableauDeBord(f, parStatut, candidatures.countByOffre_Filiere(f),
                candidatures.countEtudiantsPlaces(f), utilisateurs.countByRoleAndFiliere(Role.ETUDIANT, f));
    }
}
