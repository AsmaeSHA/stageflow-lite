package fr.stageflow.service;

import fr.stageflow.domain.*;
import fr.stageflow.domain.HistoriqueStatut.TypeObjet;
import fr.stageflow.repository.FiliereRepository;
import fr.stageflow.repository.OffreRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional
public class OffreService {
    private final OffreRepository offres;
    private final FiliereRepository filieres;
    private final HistoriqueService historique;

    public OffreService(OffreRepository offres, FiliereRepository filieres, HistoriqueService historique) {
        this.offres = offres;
        this.filieres = filieres;
        this.historique = historique;
    }

    // ---------- Tuteur ----------

    public Offre creer(Utilisateur tuteur, OffreForm form) {
        exigerRole(tuteur, Role.TUTEUR);
        Filiere filiere = filiere(form.getFiliereId());
        Offre offre = new Offre(form.getTitre().trim(), form.getDescription().trim(), filiere,
                tuteur.getEntreprise(), tuteur, form.getDureeSemaines(), form.getLieu().trim(),
                form.getNombrePostes());
        offre.setDateLimite(form.getDateLimite());
        offres.save(offre);
        historique.enregistrer(TypeObjet.OFFRE, offre.getId(), null, StatutOffre.BROUILLON,
                tuteur.getIdentifiant(), "Création");
        return offre;
    }

    public Offre modifier(Utilisateur tuteur, Long id, OffreForm form) {
        Offre offre = offrePourTuteur(tuteur, id);
        if (offre.getStatut() != StatutOffre.BROUILLON) {
            throw new RegleMetierException("Seule une offre en brouillon peut être modifiée.");
        }
        offre.modifier(form.getTitre().trim(), form.getDescription().trim(), filiere(form.getFiliereId()),
                form.getDureeSemaines(), form.getLieu().trim(), form.getNombrePostes());
        offre.setDateLimite(form.getDateLimite());
        return offre;
    }

    public Offre soumettre(Utilisateur tuteur, Long id) {
        Offre offre = offrePourTuteur(tuteur, id);
        changerStatut(offre, StatutOffre.SOUMISE, tuteur, "Soumission au responsable de filière");
        offre.setMotifRefus(null);
        return offre;
    }

    @Transactional(readOnly = true)
    public List<Offre> offresDeLEntreprise(Utilisateur tuteur) {
        exigerRole(tuteur, Role.TUTEUR);
        return offres.findByEntrepriseIdOrderByIdDesc(tuteur.getEntreprise().getId());
    }

    @Transactional(readOnly = true)
    public Offre offrePourTuteur(Utilisateur tuteur, Long id) {
        exigerRole(tuteur, Role.TUTEUR);
        Offre offre = trouver(id);
        if (!offre.getEntreprise().getId().equals(tuteur.getEntreprise().getId())) {
            throw new AccessDeniedException("Cette offre n'appartient pas à votre entreprise");
        }
        return offre;
    }

    // ---------- Responsable ----------

    public Offre publier(Utilisateur responsable, Long id) {
        Offre offre = offrePourResponsable(responsable, id);
        changerStatut(offre, StatutOffre.PUBLIEE, responsable, "Publication");
        return offre;
    }

    public Offre refuser(Utilisateur responsable, Long id, String motif) {
        Offre offre = offrePourResponsable(responsable, id);
        if (motif == null || motif.isBlank()) {
            throw new RegleMetierException("Le motif du refus est obligatoire.");
        }
        changerStatut(offre, StatutOffre.BROUILLON, responsable, "Refus : " + motif.trim());
        offre.setMotifRefus(motif.trim());
        return offre;
    }

    @Transactional(readOnly = true)
    public List<Offre> offresDeLaFiliere(Utilisateur responsable) {
        exigerRole(responsable, Role.RESPONSABLE);
        return offres.findByFiliereIdAndStatutInOrderByIdDesc(responsable.getFiliere().getId(),
                Set.of(StatutOffre.SOUMISE, StatutOffre.PUBLIEE, StatutOffre.POURVUE));
    }

    /** Une offre brouillon n'est pas encore visible du responsable. */
    @Transactional(readOnly = true)
    public Offre offrePourResponsable(Utilisateur responsable, Long id) {
        exigerRole(responsable, Role.RESPONSABLE);
        Offre offre = trouver(id);
        if (!offre.getFiliere().getId().equals(responsable.getFiliere().getId())
                || offre.getStatut() == StatutOffre.BROUILLON) {
            throw new AccessDeniedException("Cette offre ne concerne pas votre filière");
        }
        return offre;
    }

    // ---------- Étudiant ----------

    @Transactional(readOnly = true)
    public List<Offre> rechercher(Utilisateur etudiant, String motCle, String lieu) {
        exigerRole(etudiant, Role.ETUDIANT);
        return offres.rechercherPubliees(etudiant.getFiliere().getId(), normaliser(motCle), normaliser(lieu),
                LocalDate.now());
    }

    @Transactional(readOnly = true)
    public Offre offrePourEtudiant(Utilisateur etudiant, Long id) {
        exigerRole(etudiant, Role.ETUDIANT);
        Offre offre = trouver(id);
        if (!offre.getFiliere().getId().equals(etudiant.getFiliere().getId())
                || offre.getStatut() != StatutOffre.PUBLIEE || offre.isDateLimiteDepassee(LocalDate.now())) {
            throw new AccessDeniedException("Offre non accessible");
        }
        return offre;
    }

    // ---------- Interne ----------

    /** Applique une transition de statut de l'offre en vérifiant RG-01 et en historisant (RG-02). */
    void changerStatut(Offre offre, StatutOffre cible, Utilisateur acteur, String commentaire) {
        StatutOffre ancien = offre.getStatut();
        if (!ancien.peutPasserA(cible)) {
            throw new RegleMetierException("Passage impossible de « " + ancien.getLibelle() + " » à « "
                    + cible.getLibelle() + " ».");
        }
        offre.setStatut(cible);
        historique.enregistrer(TypeObjet.OFFRE, offre.getId(), ancien, cible, acteur.getIdentifiant(), commentaire);
    }

    private Offre trouver(Long id) {
        return offres.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Offre introuvable"));
    }

    private Filiere filiere(Long id) {
        return filieres.findById(id).orElseThrow(() -> new RegleMetierException("Filière inconnue"));
    }

    static void exigerRole(Utilisateur u, Role role) {
        if (u == null || u.getRole() != role) {
            throw new AccessDeniedException("Action réservée au rôle " + role.getLibelle());
        }
    }

    private static String normaliser(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
    }
}
