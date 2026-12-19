package com.stageflow.web;

import com.stageflow.domain.*;
import com.stageflow.service.*;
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

    public TuteurController(UtilisateurCourant courant, OffreService offres, CandidatureService candidatures,
                            HistoriqueService historique) {
        this.courant = courant;
        this.offres = offres;
        this.candidatures = candidatures;
        this.historique = historique;
    }

    @GetMapping("/offres")
    public String liste(Model model) {
        model.addAttribute("offres", offres.offresDeLEntreprise(courant.get()));
        return "tuteur/offres";
    }

    @GetMapping("/offres/nouvelle")
    public String nouvelle(Model model) {
        OffreService.exigerRole(courant.get(), Role.TUTEUR);
        model.addAttribute("offreForm", new OffreForm());
        return formulaire(model, null);
    }

    @PostMapping("/offres")
    public String creer(@Valid @ModelAttribute("offreForm") OffreForm form, BindingResult br, Model model, RedirectAttributes ra) {
        if (br.hasErrors()) return formulaire(model, null);
        Offre o = offres.creer(courant.get(), form);
        ra.addFlashAttribute("succes", "Offre créée en brouillon.");
        return "redirect:/tuteur/offres/" + o.getId();
    }

    @GetMapping("/offres/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Utilisateur u = courant.get();
        model.addAttribute("offre", offres.consulter(u, id));
        model.addAttribute("candidatures", candidatures.candidaturesRecues(u, id));
        model.addAttribute("historique", historique.historique(TypeEntite.OFFRE, id));
        return "tuteur/offre";
    }

    @GetMapping("/offres/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        Offre o = offres.consulter(courant.get(), id);
        model.addAttribute("offreForm", OffreForm.depuis(o));
        return formulaire(model, o);
    }

    @PostMapping("/offres/{id}")
    public String enregistrer(@PathVariable Long id, @Valid @ModelAttribute("offreForm") OffreForm form, BindingResult br,
                              Model model, RedirectAttributes ra) {
        if (br.hasErrors()) return formulaire(model, offres.consulter(courant.get(), id));
        offres.modifier(courant.get(), id, form);
        ra.addFlashAttribute("succes", "Offre modifiée.");
        return "redirect:/tuteur/offres/" + id;
    }

    private String formulaire(Model model, Offre offre) {
        model.addAttribute("filieres", offres.toutesLesFilieres());
        model.addAttribute("offre", offre);
        return "tuteur/offre-form";
    }

    @PostMapping("/offres/{id}/soumettre")
    public String soumettre(@PathVariable Long id, RedirectAttributes ra) {
        offres.soumettre(courant.get(), id);
        ra.addFlashAttribute("succes", "Offre soumise au responsable de filière.");
        return "redirect:/tuteur/offres/" + id;
    }

    @GetMapping("/candidatures/{id}")
    public String candidature(@PathVariable Long id, Model model) {
        Candidature c = candidatures.consulterPourTuteur(courant.get(), id);
        model.addAttribute("candidature", c);
        model.addAttribute("historique", historique.historique(TypeEntite.CANDIDATURE, id));
        return "tuteur/candidature";
    }

    @PostMapping("/candidatures/{id}/etude")
    public String etude(@PathVariable Long id, RedirectAttributes ra) {
        return traiter(candidatures.mettreEnEtude(courant.get(), id), "Candidature mise en étude.", ra);
    }

    @PostMapping("/candidatures/{id}/retenir")
    public String retenir(@PathVariable Long id, RedirectAttributes ra) {
        return traiter(candidatures.retenir(courant.get(), id), "Candidature retenue.", ra);
    }

    @PostMapping("/candidatures/{id}/refuser")
    public String refuser(@PathVariable Long id, RedirectAttributes ra) {
        return traiter(candidatures.refuser(courant.get(), id), "Candidature refusée.", ra);
    }

    private String traiter(Candidature c, String message, RedirectAttributes ra) {
        ra.addFlashAttribute("succes", message);
        return "redirect:/tuteur/offres/" + c.getOffre().getId();
    }
}
