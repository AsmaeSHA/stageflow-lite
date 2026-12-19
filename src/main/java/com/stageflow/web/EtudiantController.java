package com.stageflow.web;

import com.stageflow.domain.*;
import com.stageflow.service.*;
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

    public EtudiantController(UtilisateurCourant courant, OffreService offres, CandidatureService candidatures) {
        this.courant = courant;
        this.offres = offres;
        this.candidatures = candidatures;
    }

    @GetMapping("/offres")
    public String offres(@RequestParam(required = false) String q, @RequestParam(required = false) String lieu, Model model) {
        Utilisateur u = courant.get();
        model.addAttribute("offres", offres.rechercher(u, q, lieu));
        model.addAttribute("q", q);
        model.addAttribute("lieu", lieu);
        return "etudiant/offres";
    }

    @GetMapping("/offres/{id}")
    public String offre(@PathVariable Long id, Model model) {
        Utilisateur u = courant.get();
        Offre o = offres.consulter(u, id);
        model.addAttribute("offre", o);
        model.addAttribute("dejaCandidate", candidatures.aDejaCandidate(u, o));
        return "etudiant/offre";
    }

    @PostMapping("/offres/{id}/candidature")
    public String candidater(@PathVariable Long id, @RequestParam(defaultValue = "") String lettre, RedirectAttributes ra) {
        candidatures.candidater(courant.get(), id, lettre);
        ra.addFlashAttribute("succes", "Votre candidature a été envoyée.");
        return "redirect:/etudiant/candidatures";
    }

    @GetMapping("/candidatures")
    public String candidatures(Model model) {
        model.addAttribute("candidatures", candidatures.mesCandidatures(courant.get()));
        return "etudiant/candidatures";
    }

    @PostMapping("/candidatures/{id}/accepter")
    public String accepter(@PathVariable Long id, RedirectAttributes ra) {
        candidatures.accepter(courant.get(), id);
        ra.addFlashAttribute("succes", "Stage accepté. Vos autres candidatures actives ont été retirées.");
        return "redirect:/etudiant/candidatures";
    }

    @PostMapping("/candidatures/{id}/retirer")
    public String retirer(@PathVariable Long id, RedirectAttributes ra) {
        candidatures.retirer(courant.get(), id);
        ra.addFlashAttribute("succes", "Candidature retirée.");
        return "redirect:/etudiant/candidatures";
    }
}
