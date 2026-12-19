package fr.stageflow.web;

import fr.stageflow.domain.HistoriqueStatut.TypeObjet;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.service.CandidatureService;
import fr.stageflow.service.HistoriqueService;
import fr.stageflow.service.OffreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/etudiant")
public class EtudiantController {
    private final UtilisateurCourant courant;
    private final OffreService offres;
    private final CandidatureService candidatures;
    private final HistoriqueService historique;

    public EtudiantController(UtilisateurCourant courant, OffreService offres, CandidatureService candidatures,
                              HistoriqueService historique) {
        this.courant = courant;
        this.offres = offres;
        this.candidatures = candidatures;
        this.historique = historique;
    }

    @GetMapping("/offres")
    public String offres(@RequestParam(defaultValue = "") String motCle, @RequestParam(defaultValue = "") String lieu,
                         Model model) {
        Utilisateur u = courant.get();
        model.addAttribute("offres", offres.rechercher(u, motCle, lieu));
        model.addAttribute("motCle", motCle);
        model.addAttribute("lieu", lieu);
        return "etudiant/offres";
    }

    @GetMapping("/offres/{id}")
    public String offre(@PathVariable Long id, Model model) {
        model.addAttribute("offre", offres.offrePourEtudiant(courant.get(), id));
        return "etudiant/offre";
    }

    @PostMapping("/offres/{id}/candidater")
    public String candidater(@PathVariable Long id, @RequestParam(defaultValue = "") String lettre,
                             RedirectAttributes redirect) {
        candidatures.candidater(courant.get(), id, lettre);
        redirect.addFlashAttribute("succes", "Votre candidature a été déposée.");
        return "redirect:/etudiant/candidatures";
    }

    @GetMapping("/candidatures")
    public String candidatures(Model model) {
        model.addAttribute("candidatures", candidatures.mesCandidatures(courant.get()));
        return "etudiant/candidatures";
    }

    @GetMapping("/candidatures/{id}")
    public String candidature(@PathVariable Long id, Model model) {
        var c = candidatures.candidaturePourEtudiant(courant.get(), id);
        model.addAttribute("candidature", c);
        model.addAttribute("historique", historique.lister(TypeObjet.CANDIDATURE, c.getId()));
        return "etudiant/candidature";
    }

    @PostMapping("/candidatures/{id}/accepter")
    public String accepter(@PathVariable Long id, RedirectAttributes redirect) {
        candidatures.accepter(courant.get(), id);
        redirect.addFlashAttribute("succes", "Stage accepté : vos autres candidatures ont été retirées.");
        return "redirect:/etudiant/candidatures";
    }

    @PostMapping("/candidatures/{id}/retirer")
    public String retirer(@PathVariable Long id, RedirectAttributes redirect) {
        candidatures.retirer(courant.get(), id);
        redirect.addFlashAttribute("succes", "Candidature retirée.");
        return "redirect:/etudiant/candidatures";
    }
}
