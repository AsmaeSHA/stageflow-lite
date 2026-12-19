package fr.stageflow.service;

import fr.stageflow.domain.HistoriqueStatut;
import fr.stageflow.domain.HistoriqueStatut.TypeObjet;
import fr.stageflow.repository.HistoriqueStatutRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HistoriqueService {
    private final HistoriqueStatutRepository repository;

    public HistoriqueService(HistoriqueStatutRepository repository) {
        this.repository = repository;
    }

    public void enregistrer(TypeObjet type, Long objetId, Enum<?> ancien, Enum<?> nouveau, String acteur,
                            String commentaire) {
        repository.save(new HistoriqueStatut(type, objetId, ancien == null ? null : ancien.name(), nouveau.name(),
                acteur, commentaire));
    }

    public List<HistoriqueStatut> lister(TypeObjet type, Long objetId) {
        return repository.findByTypeObjetAndObjetIdOrderByIdAsc(type, objetId);
    }
}
