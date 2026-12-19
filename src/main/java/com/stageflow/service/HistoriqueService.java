package com.stageflow.service;

import com.stageflow.domain.*;
import com.stageflow.repository.HistoriqueStatutRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HistoriqueService {
    private final HistoriqueStatutRepository repository;

    public HistoriqueService(HistoriqueStatutRepository repository) { this.repository = repository; }

    public void tracer(TypeEntite type, Long entiteId, Enum<?> ancien, Enum<?> nouveau, Utilisateur acteur) {
        HistoriqueStatut h = new HistoriqueStatut();
        h.setTypeEntite(type);
        h.setEntiteId(entiteId);
        h.setAncienStatut(ancien == null ? null : ancien.name());
        h.setNouveauStatut(nouveau.name());
        h.setActeur(acteur.getNomComplet() + " (" + acteur.getIdentifiant() + ")");
        repository.save(h);
    }

    public List<HistoriqueStatut> historique(TypeEntite type, Long entiteId) {
        return repository.findByTypeEntiteAndEntiteIdOrderByIdAsc(type, entiteId);
    }
}
