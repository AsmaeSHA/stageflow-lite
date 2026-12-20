package ma.ensa.stageflow.application;

import java.time.Instant;
import java.util.List;
import ma.ensa.stageflow.domaine.Candidature;
import ma.ensa.stageflow.domaine.HistoriqueStatut;
import ma.ensa.stageflow.domaine.Offre;
import ma.ensa.stageflow.domaine.StatutOffre;
import ma.ensa.stageflow.domaine.TypeObjet;
import ma.ensa.stageflow.domaine.Utilisateur;
import ma.ensa.stageflow.persistance.CandidatureRepository;
import ma.ensa.stageflow.persistance.HistoriqueStatutRepository;
import ma.ensa.stageflow.persistance.OffreRepository;
import ma.ensa.stageflow.persistance.UtilisateurRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Candidature d'un étudiant aux offres publiées de sa filière (EF-06, RG-03). */
@Service
public class ServiceCandidature {

    private final OffreRepository offres;
    private final CandidatureRepository candidatures;
    private final UtilisateurRepository utilisateurs;
    private final HistoriqueStatutRepository historiques;

    public ServiceCandidature(OffreRepository offres, CandidatureRepository candidatures,
                              UtilisateurRepository utilisateurs, HistoriqueStatutRepository historiques) {
        this.offres = offres;
        this.candidatures = candidatures;
        this.utilisateurs = utilisateurs;
        this.historiques = historiques;
    }

    @Transactional(readOnly = true)
    public List<OffreOuverte> listerOffres(String identifiant) {
        Long idFiliere = etudiant(identifiant).getFiliere().getId();
        return offres.findByFiliereCibleeIdAndStatutOrderById(idFiliere, StatutOffre.PUBLIEE).stream()
                .map(OffreOuverte::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public OffreOuverte consulter(Long idOffre, String identifiant) {
        return OffreOuverte.de(offreOuverte(idOffre, etudiant(identifiant)));
    }

    @Transactional
    public void candidater(Long idOffre, String lettre, String identifiant) {
        // Verrou avant de lire ses candidatures : la limite tient face à deux envois simultanés
        Utilisateur etudiant = utilisateurs.findAvecVerrouByIdentifiant(identifiant)
                .orElseThrow(ServiceCandidature::compteInconnu);
        Offre offre = offreOuverte(idOffre, etudiant);
        Candidature candidature = candidatures.save(Candidature.soumettre(etudiant, offre, lettre,
                candidatures.findByEtudiantIdOrderById(etudiant.getId())));
        historiques.save(new HistoriqueStatut(TypeObjet.CANDIDATURE, candidature.getId(), null,
                candidature.getStatut().name(), etudiant, Instant.now(), null));
    }

    @Transactional(readOnly = true)
    public List<CandidatureDeposee> mesCandidatures(String identifiant) {
        return candidatures.findByEtudiantIdOrderById(etudiant(identifiant).getId()).stream()
                .map(CandidatureDeposee::de)
                .toList();
    }

    private Utilisateur etudiant(String identifiant) {
        return utilisateurs.findByIdentifiant(identifiant).orElseThrow(ServiceCandidature::compteInconnu);
    }

    private static AccessDeniedException compteInconnu() {
        return new AccessDeniedException("Compte inconnu");
    }

    /** Refuse l'accès à une offre d'une autre filière ou qui n'est pas publiée. */
    private Offre offreOuverte(Long idOffre, Utilisateur etudiant) {
        Offre offre = offres.findById(idOffre).orElseThrow(() -> new OffreIntrouvableException(idOffre));
        if (offre.getStatut() != StatutOffre.PUBLIEE
                || !offre.getFiliereCiblee().getId().equals(etudiant.getFiliere().getId())) {
            throw new AccessDeniedException("Offre non ouverte à cet étudiant");
        }
        return offre;
    }
}
