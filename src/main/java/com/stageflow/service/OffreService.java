package com.stageflow.service;

import com.stageflow.domain.*;
import com.stageflow.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class OffreService {
    private final OffreRepository offres;
    private final FiliereRepository filieres;
    private final CandidatureRepository candidatures;
    private final HistoriqueService historique;

    public OffreService(OffreRepository offres, FiliereRepository filieres,
                        CandidatureRepository candidatures, HistoriqueService historique) {
        this.offres = offres;
        this.filieres = filieres;
        this.candidatures = candidatures;
        this.historique = historique;
    }

    // ---------- Accès (EF-02) ----------

    static boolean memeId(Object a, Object b) {
        Long ia = id(a), ib = id(b);
        return ia != null && Objects.equals(ia, ib);
    }

    private static Long id(Object o) {
        if (o instanceof Filiere f) return f.getId();
        if (o instanceof Entreprise e) return e.getId();
        return null;
    }

    @Transactional(readOnly = true)
    public Offre charger(Long id) {
        return offres.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Offre introuvable."));
    }

    /** Charge une offre si l'acteur a le droit de la voir, sinon refuse. */
    @Transactional(readOnly = true)
    public Offre consulter(Utilisateur acteur, Long id) {
        Offre o = charger(id);
        boolean autorise = switch (acteur.getRole()) {
            case TUTEUR -> memeId(o.getEntreprise(), acteur.getEntreprise());
            case RESPONSABLE -> memeId(o.getFiliere(), acteur.getFiliere()) && o.getStatut() != StatutOffre.BROUILLON;
            case ETUDIANT -> memeId(o.getFiliere(), acteur.getFiliere())
                    && ((o.getStatut() == StatutOffre.PUBLIEE && !o.estExpiree()) || candidatures.existsByOffreAndEtudiant(o, acteur));
        };
        if (!autorise) throw new AccessDeniedException("Accès refusé à cette offre.");
        return o;
    }

    private Offre chargerPourTuteur(Utilisateur tuteur, Long id) {
        exigerRole(tuteur, Role.TUTEUR);
        Offre o = charger(id);
        if (!memeId(o.getEntreprise(), tuteur.getEntreprise())) throw new AccessDeniedException("Offre d'une autre entreprise.");
        return o;
    }

    private Offre chargerPourResponsable(Utilisateur responsable, Long id) {
        exigerRole(responsable, Role.RESPONSABLE);
        Offre o = charger(id);
        if (!memeId(o.getFiliere(), responsable.getFiliere())) throw new AccessDeniedException("Offre d'une autre filière.");
        return o;
    }

    public static void exigerRole(Utilisateur u, Role role) {
        if (u.getRole() != role) throw new AccessDeniedException("Action réservée au rôle " + role.getLibelle() + ".");
    }

    // ---------- Listes ----------

    @Transactional(readOnly = true)
    public List<Offre> offresDeLEntreprise(Utilisateur tuteur) {
        exigerRole(tuteur, Role.TUTEUR);
        return offres.findByEntrepriseOrderByIdDesc(tuteur.getEntreprise());
    }

    @Transactional(readOnly = true)
    public List<Offre> offresDeLaFiliere(Utilisateur responsable) {
        exigerRole(responsable, Role.RESPONSABLE);
        return offres.findByFiliereAndStatutNotOrderByIdDesc(responsable.getFiliere(), StatutOffre.BROUILLON);
    }

    @Transactional(readOnly = true)
    public List<Offre> rechercher(Utilisateur etudiant, String motCle, String lieu) {
        exigerRole(etudiant, Role.ETUDIANT);
        return offres.rechercherPubliees(etudiant.getFiliere(), normaliser(motCle), normaliser(lieu), java.time.LocalDate.now());
    }

    private static String normaliser(String s) { return s == null ? "" : s.trim(); }

    // ---------- Tuteur : création / modification / soumission ----------

    public Offre creer(Utilisateur tuteur, OffreForm form) {
        exigerRole(tuteur, Role.TUTEUR);
        Offre o = new Offre();
        o.setEntreprise(tuteur.getEntreprise());
        o.setAuteur(tuteur);
        appliquer(o, form);
        o.setStatut(StatutOffre.BROUILLON);
        offres.save(o);
        historique.tracer(TypeEntite.OFFRE, o.getId(), null, StatutOffre.BROUILLON, tuteur);
        return o;
    }

    public Offre modifier(Utilisateur tuteur, Long id, OffreForm form) {
        Offre o = chargerPourTuteur(tuteur, id);
        if (o.getStatut() != StatutOffre.BROUILLON) {
            throw new RegleMetierException("Seule une offre en brouillon peut être modifiée.");
        }
        appliquer(o, form);
        return o;
    }

    private void appliquer(Offre o, OffreForm f) {
        Filiere filiere = filieres.findById(f.getFiliereId())
                .orElseThrow(() -> new RegleMetierException("Filière inconnue."));
        o.setTitre(f.getTitre().trim());
        o.setDescription(f.getDescription().trim());
        o.setFiliere(filiere);
        o.setDureeSemaines(f.getDureeSemaines());
        o.setLieu(f.getLieu().trim());
        o.setNombrePostes(f.getNombrePostes());
        o.setDateLimite(f.getDateLimite());
    }

    public void soumettre(Utilisateur tuteur, Long id) {
        Offre o = chargerPourTuteur(tuteur, id);
        changerStatut(o, StatutOffre.SOUMISE, tuteur);
        o.setMotifRefus(null);
    }

    // ---------- Responsable : publication / refus ----------

    public void publier(Utilisateur responsable, Long id) {
        Offre o = chargerPourResponsable(responsable, id);
        changerStatut(o, StatutOffre.PUBLIEE, responsable);
        o.setMotifRefus(null);
    }

    public void refuser(Utilisateur responsable, Long id, String motif) {
        Offre o = chargerPourResponsable(responsable, id);
        if (motif == null || motif.isBlank()) throw new RegleMetierException("Le motif du refus est obligatoire.");
        changerStatut(o, StatutOffre.BROUILLON, responsable);
        o.setMotifRefus(motif.trim());
    }

    /** Applique une transition de statut conforme à RG-01 et l'historise (RG-02). */
    void changerStatut(Offre o, StatutOffre cible, Utilisateur acteur) {
        StatutOffre ancien = o.getStatut();
        if (!ancien.peutPasserA(cible)) {
            throw new RegleMetierException("Passage impossible : " + ancien.getLibelle() + " → " + cible.getLibelle() + ".");
        }
        o.setStatut(cible);
        offres.save(o);
        historique.tracer(TypeEntite.OFFRE, o.getId(), ancien, cible, acteur);
    }

    @Transactional(readOnly = true)
    public List<Filiere> toutesLesFilieres() { return filieres.findAll(); }
}
