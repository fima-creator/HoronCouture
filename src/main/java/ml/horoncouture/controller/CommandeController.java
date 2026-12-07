package ml.horoncouture.controller;

import ml.horoncouture.model.Commande;
import ml.horoncouture.model.StatutCommande;
import ml.horoncouture.service.ClientService;
import ml.horoncouture.service.CommandeService;
import ml.horoncouture.service.RegleMetierException;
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
public class CommandeController {

    private final CommandeService commandeService;
    private final ClientService clientService;

    public CommandeController(
            CommandeService commandeService,
            ClientService clientService) {

        this.commandeService = commandeService;
        this.clientService = clientService;
    }

    @GetMapping("/commandes")
    public String gestionCommandes(
            @RequestParam(value = "statut", required = false) StatutCommande statut,
            @RequestParam(value = "clientId", required = false) Long clientId,
            Model model) {

        model.addAttribute("commandes", commandeService.lister(statut));
        model.addAttribute("clients", clientService.lister(null));
        model.addAttribute("statuts", StatutCommande.values());
        model.addAttribute("statutFiltre", statut);
        model.addAttribute("clientIdChoisi", clientId);
        model.addAttribute("aujourdhui", LocalDate.now());

        return "commandes";
    }

    @PostMapping("/commandes/ajouter")
    public String ajouterCommande(
            @RequestParam("clientId") Long clientId,
            @RequestParam("typeVetement") String typeVetement,
            @RequestParam(value = "notes", required = false) String notes,
            @RequestParam("prix") long prix,
            @RequestParam("dateCommande")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateCommande,
            @RequestParam("dateLivraison")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateLivraison,
            RedirectAttributes redirectAttributes) {

        try {
            Commande commande = commandeService.creer(
                    clientId, typeVetement, notes, prix, dateCommande, dateLivraison);

            redirectAttributes.addFlashAttribute(
                    "message",
                    "La commande n° " + commande.getId() + " de "
                    + commande.getClient().getNom() + " a été enregistrée.");

        } catch (RegleMetierException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
        }

        return "redirect:/commandes";
    }

    @GetMapping("/commandes/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model) {

        model.addAttribute("commande", commandeService.trouver(id));
        model.addAttribute("clients", clientService.lister(null));

        return "commande-form";
    }

    @PostMapping("/commandes/{id}/modifier")
    public String modifierCommande(
            @PathVariable Long id,
            @RequestParam("clientId") Long clientId,
            @RequestParam("typeVetement") String typeVetement,
            @RequestParam(value = "notes", required = false) String notes,
            @RequestParam("prix") long prix,
            @RequestParam("dateCommande")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateCommande,
            @RequestParam("dateLivraison")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateLivraison,
            RedirectAttributes redirectAttributes) {

        try {
            commandeService.modifier(
                    id, clientId, typeVetement, notes, prix, dateCommande, dateLivraison);

            redirectAttributes.addFlashAttribute(
                    "message", "La commande n° " + id + " a été modifiée.");
            return "redirect:/commandes";

        } catch (RegleMetierException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/commandes/" + id + "/modifier";
        }
    }

    @PostMapping("/commandes/{id}/statut")
    public String changerStatut(
            @PathVariable Long id,
            @RequestParam("statut") StatutCommande statut,
            RedirectAttributes redirectAttributes) {

        try {
            commandeService.changerStatut(id, statut);
            redirectAttributes.addFlashAttribute(
                    "message",
                    "La commande n° " + id + " est maintenant : " + statut.getLibelle() + ".");
        } catch (RegleMetierException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
        }

        return "redirect:/commandes";
    }

    @PostMapping("/commandes/{id}/supprimer")
    public String supprimerCommande(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            commandeService.supprimer(id);
            redirectAttributes.addFlashAttribute(
                    "message", "La commande n° " + id + " a été supprimée.");
        } catch (RegleMetierException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
        }

        return "redirect:/commandes";
    }
}
