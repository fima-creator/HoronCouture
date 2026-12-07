package ml.horoncouture.controller;

import ml.horoncouture.model.Client;
import ml.horoncouture.model.Commande;
import ml.horoncouture.model.StatutCommande;
import ml.horoncouture.repository.MesureRepository;
import ml.horoncouture.service.ClientService;
import ml.horoncouture.service.CommandeService;
import ml.horoncouture.service.RegleMetierException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class ClientController {

    private final ClientService clientService;
    private final CommandeService commandeService;
    private final MesureRepository mesureRepository;

    public ClientController(
            ClientService clientService,
            CommandeService commandeService,
            MesureRepository mesureRepository) {

        this.clientService = clientService;
        this.commandeService = commandeService;
        this.mesureRepository = mesureRepository;
    }

    @GetMapping("/clients")
    public String gestionClients(
            @RequestParam(value = "q", required = false) String recherche,
            Model model) {

        model.addAttribute("clients", clientService.lister(recherche));
        model.addAttribute("q", recherche == null ? "" : recherche.trim());

        return "clients";
    }

    @PostMapping("/clients/ajouter")
    public String ajouterClient(
            @RequestParam("nom") String nom,
            @RequestParam("telephone") String telephone,
            @RequestParam(value = "adresse", required = false) String adresse,
            RedirectAttributes redirectAttributes) {

        try {
            Client client = clientService.creer(nom, telephone, adresse);
            redirectAttributes.addFlashAttribute(
                    "message",
                    "Le client " + client.getNom() + " a été enregistré.");
        } catch (RegleMetierException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
        }

        return "redirect:/clients";
    }

    /** La fiche d'un client : ses mesures, ses commandes et ce qu'il doit encore payer. */
    @GetMapping("/clients/{id}")
    public String ficheClient(@PathVariable Long id, Model model) {

        Client client = clientService.trouver(id);
        List<Commande> commandes = commandeService.listerPourClient(id);

        long totalCommande = 0;
        long totalPaye = 0;

        for (Commande commande : commandes) {
            if (commande.getStatut() != StatutCommande.ANNULEE) {
                totalCommande += commande.getPrix();
            }
            totalPaye += commande.getTotalPaye();
        }

        model.addAttribute("client", client);
        model.addAttribute("mesures", mesureRepository.findByClientId(id));
        model.addAttribute("commandes", commandes);
        model.addAttribute("totalCommande", totalCommande);
        model.addAttribute("totalPaye", totalPaye);
        model.addAttribute("resteAPayer", totalCommande - totalPaye);

        return "client-fiche";
    }

    @GetMapping("/clients/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model) {

        model.addAttribute("client", clientService.trouver(id));

        return "client-form";
    }

    @PostMapping("/clients/{id}/modifier")
    public String modifierClient(
            @PathVariable Long id,
            @RequestParam("nom") String nom,
            @RequestParam("telephone") String telephone,
            @RequestParam(value = "adresse", required = false) String adresse,
            RedirectAttributes redirectAttributes) {

        try {
            Client client = clientService.modifier(id, nom, telephone, adresse);
            redirectAttributes.addFlashAttribute(
                    "message",
                    "Les informations de " + client.getNom() + " ont été modifiées.");
            return "redirect:/clients/" + id;

        } catch (RegleMetierException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/clients/" + id + "/modifier";
        }
    }

    @PostMapping("/clients/{id}/supprimer")
    public String supprimerClient(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            clientService.supprimer(id);
            redirectAttributes.addFlashAttribute("message", "Le client a été supprimé.");
        } catch (RegleMetierException e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
        }

        return "redirect:/clients";
    }
}
