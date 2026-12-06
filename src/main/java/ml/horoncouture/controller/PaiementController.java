/*package ml.horoncouture.controller;

public class PaiementController {
    
}
*/
package ml.horoncouture.controller;

import ml.horoncouture.model.Commande;
import ml.horoncouture.model.Paiement;
import ml.horoncouture.repository.CommandeRepository;
import ml.horoncouture.repository.PaiementRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PaiementController {

    private final PaiementRepository paiementRepository;
    private final CommandeRepository commandeRepository;

    public PaiementController(
            PaiementRepository paiementRepository,
            CommandeRepository commandeRepository) {
        this.paiementRepository = paiementRepository;
        this.commandeRepository = commandeRepository;
    }

    @GetMapping("/paiements")
    public String gestionPaiements(Model model) {
        model.addAttribute("paiements", paiementRepository.findAll());
        model.addAttribute("commandes", commandeRepository.findAll());

        return "paiements";
    }

    @PostMapping("/paiements/ajouter")
    public String ajouterPaiement(
            @RequestParam("commandeId") Long commandeId,
            @RequestParam("montant") double montant,
            @RequestParam("datePaiement") String datePaiement,
            @RequestParam("modePaiement") String modePaiement,
            RedirectAttributes redirectAttributes) {

        Commande commande = commandeRepository.findById(commandeId)
                .orElse(null);

        if (commande == null) {
            redirectAttributes.addFlashAttribute(
                    "erreur", "La commande sélectionnée n'existe pas.");
            return "redirect:/paiements";
        }

        if (montant <= 0) {
            redirectAttributes.addFlashAttribute(
                    "erreur", "Le montant doit être supérieur à zéro.");
            return "redirect:/paiements";
        }

        Paiement paiement = new Paiement();
        paiement.setCommandeId(commandeId);
        paiement.setMontant(montant);
        paiement.setDatePaiement(datePaiement);
        paiement.setModePaiement(modePaiement);

        paiementRepository.save(paiement);

        redirectAttributes.addFlashAttribute(
                "message", "Le paiement a été enregistré avec succès.");

        return "redirect:/paiements";
    }
}
