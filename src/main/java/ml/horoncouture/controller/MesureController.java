
package ml.horoncouture.controller;

import ml.horoncouture.model.Client;
import ml.horoncouture.model.Mesure;
import ml.horoncouture.model.MesureValeur;
import ml.horoncouture.repository.ClientRepository;
import ml.horoncouture.repository.MesureRepository;
import ml.horoncouture.service.IntrouvableException;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Controller
public class MesureController {

    private final MesureRepository mesureRepository;
    private final ClientRepository clientRepository;

    private static final List<String> CATALOGUE_HOMME = List.of(
        "Épaule",
        "Longueur boubou",
        "Longueur chemise",
        "Longueur de manche courte",
        "Longueur manche longue",
        "Longueur pantalon",
        "Tour de cou",
        "Tour de cuisse",
        "Tour de fesse",
        "Tour de manche courte",
        "Tour de manche longue",
        "Tour de poitrine",
        "Tour de taille"
    );

    private static final List<String> CATALOGUE_FEMME = List.of(
        "Épaule",
        "Longueur chemisier",
        "Longueur de jupe courte",
        "Longueur de jupe longue",
        "Longueur de manche courte",
        "Longueur de manche longue",
        "Longueur de taille",
        "Tour de fesse",
        "Tour de poitrine",
        "Tour de taille"
    );

    public MesureController(
            MesureRepository mesureRepository,
            ClientRepository clientRepository) {

        this.mesureRepository = mesureRepository;
        this.clientRepository = clientRepository;
    }

    private List<String> cataloguePourSexe(String sexe) {

        if ("Homme".equals(sexe)) {
            return CATALOGUE_HOMME;
        }

        if ("Femme".equals(sexe)) {
            return CATALOGUE_FEMME;
        }

        return List.of();
    }

    /**
     * Prépare le formulaire.
     * mesureId : le numéro de la fiche quand on la modifie (sinon null).
     * clientIdChoisi : le client à garder sélectionné dans la liste.
     * Ces deux valeurs sont gardées ici (et pas dans la fiche) pour ne pas
     * les perdre quand le formulaire est affiché de nouveau après une erreur.
     */
    private void preparerFormulaire(Model model, Long mesureId, Long clientIdChoisi) {
        model.addAttribute("clients", clientRepository.findAllByOrderByNomAsc());
        model.addAttribute("catalogueHomme", CATALOGUE_HOMME);
        model.addAttribute("catalogueFemme", CATALOGUE_FEMME);
        model.addAttribute("mesureId", mesureId);
        model.addAttribute("clientIdChoisi", clientIdChoisi);
    }

    @GetMapping("/mesures")
    public String afficherMesures(Model model) {

        model.addAttribute("mesures", mesureRepository.findAll());

        return "mesures";
    }

    @GetMapping("/mesures/nouvelle")
    public String nouvelleMesure(
            @RequestParam(value = "clientId", required = false) Long clientId,
            Model model) {

        model.addAttribute("mesure", new Mesure());
        preparerFormulaire(model, null, clientId);

        return "mesure-form";
    }

    @Transactional
    @PostMapping("/mesures/enregistrer")
    public String enregistrerMesure(
            @ModelAttribute Mesure mesure,
            @RequestParam("clientId") Long clientId,
            @RequestParam(value = "id", required = false) Long id,
            Model model) {

        Optional<Client> clientTrouve =
                clientRepository.findById(clientId);

        if (clientTrouve.isEmpty()) {
            return afficherErreur(
                model, mesure, id, clientId, "Le client sélectionné est introuvable."
            );
        }

        List<String> catalogue = cataloguePourSexe(mesure.getSexe());

        if (catalogue.isEmpty()) {
            return afficherErreur(
                model, mesure, id, clientId, "Veuillez choisir Homme ou Femme."
            );
        }

        if (mesure.getTypeVetement() == null
                || mesure.getTypeVetement().isBlank()) {
            return afficherErreur(
                model, mesure, id, clientId, "Veuillez préciser le type de vêtement."
            );
        }

        List<MesureValeur> valeursRecues = mesure.getValeurs();

        if (valeursRecues == null
                || valeursRecues.size() != catalogue.size()) {
            return afficherErreur(
                model, mesure, id, clientId,
                "Le formulaire doit contenir toutes les mensurations du catalogue."
            );
        }

        Map<String, Double> valeursParNom = new HashMap<>();
        Set<String> nomsRecus = new HashSet<>();

        for (MesureValeur valeur : valeursRecues) {

            if (valeur == null
                    || valeur.getNomMesure() == null
                    || !catalogue.contains(valeur.getNomMesure())) {
                return afficherErreur(
                    model, mesure, id, clientId,
                    "Une mensuration ne correspond pas au catalogue autorisé."
                );
            }

            String nom = valeur.getNomMesure();
            Double nombre = valeur.getValeurCm();

            if (!nomsRecus.add(nom)) {
                return afficherErreur(
                    model, mesure, id, clientId,
                    "Une mensuration est présente plusieurs fois."
                );
            }

            if (nombre == null
                    || !Double.isFinite(nombre)
                    || nombre < 0) {
                return afficherErreur(
                    model, mesure, id, clientId,
                    "Toutes les mensurations doivent avoir une valeur positive ou nulle."
                );
            }

            valeursParNom.put(nom, nombre);
        }

        if (!nomsRecus.equals(new HashSet<>(catalogue))) {
            return afficherErreur(
                model, mesure, id, clientId,
                "Certaines mensurations du catalogue sont manquantes."
            );
        }

        Mesure cible;

        if (id != null) {

            Optional<Mesure> existanteTrouvee =
                    mesureRepository.findById(id);

            if (existanteTrouvee.isEmpty()) {
                return afficherErreur(
                    model, mesure, id, clientId,
                    "La fiche à modifier est introuvable."
                );
            }

            cible = existanteTrouvee.get();

            cible.setClient(clientTrouve.get());
            cible.setSexe(mesure.getSexe());
            cible.setTypeVetement(mesure.getTypeVetement());

            cible.getValeurs().clear();

        } else {

            cible = new Mesure();
            cible.setClient(clientTrouve.get());
            cible.setSexe(mesure.getSexe());
            cible.setTypeVetement(mesure.getTypeVetement());
            cible.setDateMesure(LocalDate.now());
        }

        if (cible.getDateMesure() == null) {
            cible.setDateMesure(LocalDate.now());
        }

        for (String nom : catalogue) {

            MesureValeur nouvelleValeur = new MesureValeur();

            nouvelleValeur.setNomMesure(nom);
            nouvelleValeur.setValeurCm(valeursParNom.get(nom));
            nouvelleValeur.setMesure(cible);

            cible.getValeurs().add(nouvelleValeur);
        }

        mesureRepository.save(cible);

        return "redirect:/mesures";
    }

    private String afficherErreur(
            Model model, Mesure mesure, Long id, Long clientId, String message) {

        model.addAttribute("mesure", mesure);
        preparerFormulaire(model, id, clientId);
        model.addAttribute("erreur", message);

        return "mesure-form";
    }

    @GetMapping("/mesures/modifier/{id}")
    public String modifierMesure(
            @PathVariable Long id, Model model) {

        Mesure mesure = mesureRepository.findById(id)
                .orElseThrow(() ->
                    new IntrouvableException("Cette fiche de mensurations n'existe pas."));

        Long clientId = mesure.getClient() == null
                ? null
                : mesure.getClient().getId();

        model.addAttribute("mesure", mesure);
        preparerFormulaire(model, mesure.getId(), clientId);

        return "mesure-form";
    }

    @PostMapping("/mesures/supprimer/{id}")
    public String supprimerMesure(@PathVariable Long id) {

        Mesure mesure = mesureRepository.findById(id)
                .orElseThrow(() ->
                    new IntrouvableException("Cette fiche de mensurations n'existe pas."));

        mesureRepository.delete(mesure);

        return "redirect:/mesures";
    }
}
