package fr.stageflow.web;

import fr.stageflow.domain.HistoriqueStatut.TypeObjet;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.FiliereRepository;
import fr.stageflow.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tuteur")
public class TuteurController {
    private final UtilisateurCourant courant;
    private final OffreService offres;
    private final CandidatureService candidatures;
    private final HistoriqueService historique;
    private final FiliereRepository filieres;

    public TuteurController(UtilisateurCourant courant, OffreService offres, CandidatureService candidatures,
                            HistoriqueService historique, FiliereRepository filieres) {
        this.courant = courant;
        this.offres = offres;
        this.candidatures = candidatures;
        this.historique = historique;
        this.filieres = filieres;
    }

    @GetMapping("/offres")
    public String offres(Model model) {
        model.addAttribute("offres", offres.offresDeLEntreprise(courant.get()));
        return "tuteur/offres";
    }

    @GetMapping("/offres/nouvelle")
    public String nouvelle(Model model) {
        model.addAttribute("offreForm", new OffreForm());
        model.addAttribute("filieres", filieres.findAll());
        model.addAttribute("action", "/tuteur/offres");
        model.addAttribute("titrePage", "Nouvelle offre");
        return "tuteur/offre-form";
    }

    @PostMapping("/offres")
    public String creer(@Valid @ModelAttribute("offreForm") OffreForm form, BindingResult result, Model model,
                        RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("filieres", filieres.findAll());
            model.addAttribute("action", "/tuteur/offres");
            model.addAttribute("titrePage", "Nouvelle offre");
            return "tuteur/offre-form";
        }
        Offre offre = offres.creer(courant.get(), form);
        redirect.addFlashAttribute("succes", "Offre créée en brouillon.");
        return "redirect:/tuteur/offres/" + offre.getId();
    }

    @GetMapping("/offres/{id}")
    public String offre(@PathVariable Long id, Model model) {
        Utilisateur u = courant.get();
        Offre offre = offres.offrePourTuteur(u, id);
        model.addAttribute("offre", offre);
        model.addAttribute("candidatures", candidatures.candidaturesDeLOffre(u, id));
        model.addAttribute("historique", historique.lister(TypeObjet.OFFRE, id));
        return "tuteur/offre";
    }

    @GetMapping("/offres/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        Offre o = offres.offrePourTuteur(courant.get(), id);
        OffreForm form = new OffreForm();
        form.setTitre(o.getTitre());
        form.setDescription(o.getDescription());
        form.setFiliereId(o.getFiliere().getId());
        form.setDureeSemaines(o.getDureeSemaines());
        form.setLieu(o.getLieu());
        form.setNombrePostes(o.getNombrePostes());
        form.setDateLimite(o.getDateLimite());
        model.addAttribute("offreForm", form);
        model.addAttribute("filieres", filieres.findAll());
        model.addAttribute("action", "/tuteur/offres/" + id + "/modifier");
        model.addAttribute("titrePage", "Modifier l'offre");
        return "tuteur/offre-form";
    }

    @PostMapping("/offres/{id}/modifier")
    public String enregistrer(@PathVariable Long id, @Valid @ModelAttribute("offreForm") OffreForm form,
                              BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            offres.offrePourTuteur(courant.get(), id);
            model.addAttribute("filieres", filieres.findAll());
            model.addAttribute("action", "/tuteur/offres/" + id + "/modifier");
            model.addAttribute("titrePage", "Modifier l'offre");
            return "tuteur/offre-form";
        }
        offres.modifier(courant.get(), id, form);
        redirect.addFlashAttribute("succes", "Offre modifiée.");
        return "redirect:/tuteur/offres/" + id;
    }

    @PostMapping("/offres/{id}/soumettre")
    public String soumettre(@PathVariable Long id, RedirectAttributes redirect) {
        offres.soumettre(courant.get(), id);
        redirect.addFlashAttribute("succes", "Offre soumise au responsable de filière.");
        return "redirect:/tuteur/offres/" + id;
    }

    @GetMapping("/candidatures/{id}")
    public String candidature(@PathVariable Long id, Model model) {
        var c = candidatures.candidaturePourTuteur(courant.get(), id);
        model.addAttribute("candidature", c);
        model.addAttribute("historique", historique.lister(TypeObjet.CANDIDATURE, id));
        return "tuteur/candidature";
    }

    @PostMapping("/candidatures/{id}/traiter")
    public String traiter(@PathVariable Long id, @RequestParam StatutCandidature statut,
                          RedirectAttributes redirect) {
        candidatures.traiter(courant.get(), id, statut);
        redirect.addFlashAttribute("succes", "Candidature mise à jour : " + statut.getLibelle() + ".");
        return "redirect:/tuteur/candidatures/" + id;
    }
}
