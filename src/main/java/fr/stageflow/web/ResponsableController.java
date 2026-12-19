package fr.stageflow.web;

import fr.stageflow.domain.HistoriqueStatut.TypeObjet;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.service.HistoriqueService;
import fr.stageflow.service.OffreService;
import fr.stageflow.service.StatistiqueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/responsable")
public class ResponsableController {
    private final UtilisateurCourant courant;
    private final OffreService offres;
    private final StatistiqueService statistiques;
    private final HistoriqueService historique;

    public ResponsableController(UtilisateurCourant courant, OffreService offres,
                                 StatistiqueService statistiques, HistoriqueService historique) {
        this.courant = courant;
        this.offres = offres;
        this.statistiques = statistiques;
        this.historique = historique;
    }

    @GetMapping("/tableau-de-bord")
    public String tableau(Model model) {
        model.addAttribute("tableau", statistiques.tableauDeBord(courant.get()));
        return "responsable/tableau";
    }

    @GetMapping("/offres")
    public String offres(Model model) {
        model.addAttribute("offres", offres.offresDeLaFiliere(courant.get()));
        return "responsable/offres";
    }

    @GetMapping("/offres/{id}")
    public String offre(@PathVariable Long id, Model model) {
        Utilisateur u = courant.get();
        model.addAttribute("offre", offres.offrePourResponsable(u, id));
        model.addAttribute("historique", historique.lister(TypeObjet.OFFRE, id));
        return "responsable/offre";
    }

    @PostMapping("/offres/{id}/publier")
    public String publier(@PathVariable Long id, RedirectAttributes redirect) {
        offres.publier(courant.get(), id);
        redirect.addFlashAttribute("succes", "Offre publiée.");
        return "redirect:/responsable/offres/" + id;
    }

    @PostMapping("/offres/{id}/refuser")
    public String refuser(@PathVariable Long id, @RequestParam(defaultValue = "") String motif,
                          RedirectAttributes redirect) {
        offres.refuser(courant.get(), id, motif);
        redirect.addFlashAttribute("succes", "Offre refusée et renvoyée en brouillon.");
        return "redirect:/responsable/offres";
    }
}
