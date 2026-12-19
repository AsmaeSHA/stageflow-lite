package com.stageflow.web;

import com.stageflow.domain.*;
import com.stageflow.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/responsable")
public class ResponsableController {
    private final UtilisateurCourant courant;
    private final OffreService offres;
    private final TableauDeBordService tableauDeBord;
    private final HistoriqueService historique;

    public ResponsableController(UtilisateurCourant courant, OffreService offres, TableauDeBordService tableauDeBord,
                                 HistoriqueService historique) {
        this.courant = courant;
        this.offres = offres;
        this.tableauDeBord = tableauDeBord;
        this.historique = historique;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("tdb", tableauDeBord.pour(courant.get()));
        return "responsable/dashboard";
    }

    @GetMapping("/offres")
    public String liste(Model model) {
        model.addAttribute("offres", offres.offresDeLaFiliere(courant.get()));
        return "responsable/offres";
    }

    @GetMapping("/offres/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("offre", offres.consulter(courant.get(), id));
        model.addAttribute("historique", historique.historique(TypeEntite.OFFRE, id));
        return "responsable/offre";
    }

    @PostMapping("/offres/{id}/publier")
    public String publier(@PathVariable Long id, RedirectAttributes ra) {
        offres.publier(courant.get(), id);
        ra.addFlashAttribute("succes", "Offre publiée.");
        return "redirect:/responsable/offres/" + id;
    }

    @PostMapping("/offres/{id}/refuser")
    public String refuser(@PathVariable Long id, @RequestParam(defaultValue = "") String motif, RedirectAttributes ra) {
        offres.refuser(courant.get(), id, motif);
        ra.addFlashAttribute("succes", "Offre refusée et renvoyée en brouillon.");
        return "redirect:/responsable/offres";
    }
}
