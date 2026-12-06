
package ml.horoncouture.controller;

import ml.horoncouture.Client;
import ml.horoncouture.repository.ClientRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ClientController {

    private final ClientRepository clientRepository;

    public ClientController(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

 @GetMapping("/")
public String accueil() {
    return "accueil";
}

@GetMapping("/clients")
public String gestionClients(Model model) {
    model.addAttribute("clients", clientRepository.findAll());
    return "index";
}

    @PostMapping("/clients/ajouter")
    public String ajouterClient(
            @RequestParam("nom") String nom,
            @RequestParam("telephone") String telephone,
            @RequestParam(value = "adresse", required = false) String adresse,
            RedirectAttributes redirectAttributes) {

        Client client = new Client(nom, telephone, adresse);
        clientRepository.save(client);

        redirectAttributes.addFlashAttribute(
                "message",
                "Le client " + nom + " a été enregistré."
        );

return "redirect:/clients";    }
}
