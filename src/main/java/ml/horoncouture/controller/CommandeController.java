
package ml.horoncouture.controller;

import ml.horoncouture.model.Commande;
import ml.horoncouture.repository.CommandeRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CommandeController {

    private final CommandeRepository commandeRepository;

    public CommandeController(CommandeRepository commandeRepository) {
        this.commandeRepository = commandeRepository;
    }

    @GetMapping("/commandes")
    public String gestionCommandes(Model model) {
        model.addAttribute("commandes", commandeRepository.findAll());
        return "commandes";
    }

    @PostMapping("/commandes/ajouter")
    public String ajouterCommande(
            @RequestParam("nomClient") String nomClient,
            @RequestParam("typeVetement") String typeVetement,
            @RequestParam("prix") double prix,
            @RequestParam("dateCommande") String dateCommande,
            @RequestParam("dateLivraison") String dateLivraison,
            RedirectAttributes redirectAttributes) {

        Commande commande = new Commande();
        commande.setNomClient(nomClient);
        commande.setTypeVetement(typeVetement);
        commande.setPrix(prix);
        commande.setDateCommande(dateCommande);
        commande.setDateLivraison(dateLivraison);
        commande.setStatut("En attente");

        commandeRepository.save(commande);

        redirectAttributes.addFlashAttribute(
                "message",
                "La commande de " + nomClient + " a été enregistrée."
        );

        return "redirect:/commandes";
    }
}
