package ml.horoncouture.controller;

import ml.horoncouture.model.ModePaiement;
import ml.horoncouture.model.Paiement;
import ml.horoncouture.service.PaiementService;
import ml.horoncouture.service.RegleMetierException;
import ml.horoncouture.util.Format;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class PaiementController {

    private final PaiementService paiementService;

    public PaiementController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    @GetMapping("/paiements")
    public String gestionPaiements(
            @RequestParam(value = "commandeId", required = false) Long commandeId,
            Model model) {

        model.addAttribute("commandes", paiementService.commandesAPayer());
        model.addAttribute("paiements", paiementService.historique());
        model.addAttribute("modes", ModePaiement.values());
        model.addAttribute("commandeIdChoisie", commandeId);
        model.addAttribute("aujourdhui", LocalDate.now());

        return "paiements";
    }

    @PostMapping("/paiements/ajouter")
    public String ajouterPaiement(
            @RequestParam("commandeId") Long commandeId,
            @RequestParam("montant") long montant,
            @RequestParam("datePaiement")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate datePaiement,
            @RequestParam("modePaiement") ModePaiement modePaiement,
            @RequestParam(value = "reference", required = false) String reference,
            RedirectAttributes redirectAttributes) {

        try {
            Paiement paiement = paiementService.enregistrer(
                    commandeId, montant, datePaiement, modePaiement, reference);

            long reste = paiement.getCommande().getResteAPayer();

            String texte = "Paiement de " + Format.fcfa(paiement.getMontant())
                    + " enregistré. ";
            texte += reste > 0
                    ? "Reste à payer : " + Format.fcfa(reste) + "."
                    : "La commande est payée en entier.";

            redirectAttributes.addFlashAttribute("message", texte);

        } catch (RegleMetierException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
        }

        return "redirect:/paiements";
    }

    @PostMapping("/paiements/{id}/supprimer")
    public String supprimerPaiement(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        paiementService.supprimer(id);
        redirectAttributes.addFlashAttribute("message", "Le paiement a été supprimé.");

        return "redirect:/paiements";
    }
}
