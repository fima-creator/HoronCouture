package ml.horoncouture.service;

import ml.horoncouture.model.Client;
import ml.horoncouture.repository.ClientRepository;
import ml.horoncouture.repository.CommandeRepository;
import ml.horoncouture.repository.MesureRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

/**
 * Les règles de gestion des clients :
 * contrôle des informations, recherche, suppression sans danger.
 */
@Service
@Transactional
public class ClientService {

    static final int NOM_MAX = 100;
    static final int ADRESSE_MAX = 200;
    static final int CHIFFRES_TELEPHONE_MIN = 8;
    static final int CHIFFRES_TELEPHONE_MAX = 15;

    private final ClientRepository clientRepository;
    private final CommandeRepository commandeRepository;
    private final MesureRepository mesureRepository;

    public ClientService(
            ClientRepository clientRepository,
            CommandeRepository commandeRepository,
            MesureRepository mesureRepository) {

        this.clientRepository = clientRepository;
        this.commandeRepository = commandeRepository;
        this.mesureRepository = mesureRepository;
    }

    /**
     * Liste les clients par ordre alphabétique.
     * La recherche marche sur le nom (sans tenir compte des accents
     * ni des majuscules) et sur le numéro de téléphone (sans les espaces).
     */
    @Transactional(readOnly = true)
    public List<Client> lister(String recherche) {

        List<Client> tous = clientRepository.findAllByOrderByNomAsc();

        if (recherche == null || recherche.isBlank()) {
            return tous;
        }

        String motifNom = normaliser(recherche);
        String motifTelephone = chiffres(recherche);

        List<Client> trouves = new ArrayList<>();

        for (Client client : tous) {
            boolean parNom = normaliser(client.getNom()).contains(motifNom);
            boolean parTelephone = !motifTelephone.isEmpty()
                    && chiffres(client.getTelephone()).contains(motifTelephone);

            if (parNom || parTelephone) {
                trouves.add(client);
            }
        }

        return trouves;
    }

    @Transactional(readOnly = true)
    public Client trouver(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new IntrouvableException("Ce client n'existe pas."));
    }

    public Client creer(String nom, String telephone, String adresse) {
        Client client = new Client();
        remplir(client, nom, telephone, adresse);
        return clientRepository.save(client);
    }

    public Client modifier(Long id, String nom, String telephone, String adresse) {
        Client client = trouver(id);
        remplir(client, nom, telephone, adresse);
        return clientRepository.save(client);
    }

    /**
     * Supprime un client seulement s'il n'a ni commande ni fiche de mensurations.
     * Sinon on perdrait l'historique de l'atelier.
     */
    public void supprimer(Long id) {
        Client client = trouver(id);

        long nombreCommandes = commandeRepository.countByClientId(id);
        if (nombreCommandes > 0) {
            throw new RegleMetierException(
                    "Impossible de supprimer " + client.getNom()
                    + " : ce client a " + nombreCommandes + " commande(s).");
        }

        long nombreMesures = mesureRepository.countByClientId(id);
        if (nombreMesures > 0) {
            throw new RegleMetierException(
                    "Impossible de supprimer " + client.getNom()
                    + " : ce client a " + nombreMesures
                    + " fiche(s) de mensurations. Supprimez-les d'abord.");
        }

        clientRepository.delete(client);
    }

    // ---------- Contrôles ----------

    private void remplir(Client client, String nom, String telephone, String adresse) {

        String nomPropre = nettoyer(nom);
        String telephonePropre = nettoyer(telephone);
        String adressePropre = nettoyer(adresse);

        if (nomPropre.isEmpty()) {
            throw new RegleMetierException("Le nom du client est obligatoire.");
        }
        if (nomPropre.length() > NOM_MAX) {
            throw new RegleMetierException(
                    "Le nom est trop long (" + NOM_MAX + " lettres au maximum).");
        }

        if (telephonePropre.isEmpty()) {
            throw new RegleMetierException("Le numéro de téléphone est obligatoire.");
        }
        int nombreChiffres = chiffres(telephonePropre).length();
        if (nombreChiffres < CHIFFRES_TELEPHONE_MIN
                || nombreChiffres > CHIFFRES_TELEPHONE_MAX) {
            throw new RegleMetierException(
                    "Le numéro de téléphone n'est pas valide : il faut au moins "
                    + CHIFFRES_TELEPHONE_MIN + " chiffres.");
        }

        if (adressePropre.length() > ADRESSE_MAX) {
            throw new RegleMetierException(
                    "L'adresse est trop longue (" + ADRESSE_MAX + " lettres au maximum).");
        }

        verifierDoublon(client.getId(), nomPropre, telephonePropre);

        client.setNom(nomPropre);
        client.setTelephone(telephonePropre);
        client.setAdresse(adressePropre.isEmpty() ? null : adressePropre);
    }

    /** Refuse un client qui a le même nom ET le même téléphone qu'un autre. */
    private void verifierDoublon(Long idActuel, String nom, String telephone) {

        String nomNormalise = normaliser(nom);
        String telephoneNormalise = chiffres(telephone);

        for (Client autre : clientRepository.findAll()) {

            boolean memeClient = idActuel != null && idActuel.equals(autre.getId());
            if (memeClient) {
                continue;
            }

            if (normaliser(autre.getNom()).equals(nomNormalise)
                    && chiffres(autre.getTelephone()).equals(telephoneNormalise)) {
                throw new RegleMetierException(
                        "Ce client existe déjà (même nom et même téléphone).");
            }
        }
    }

    // ---------- Petits outils ----------

    /** Enlève les espaces en trop. Un texte vide devient "". */
    static String nettoyer(String texte) {
        if (texte == null) {
            return "";
        }
        return texte.trim().replaceAll("\\s+", " ");
    }

    /** Minuscules et sans accents : "Traoré" devient "traore". */
    static String normaliser(String texte) {
        if (texte == null) {
            return "";
        }
        String decompose = Normalizer.normalize(texte, Normalizer.Form.NFD);
        return decompose
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .trim()
                .replaceAll("\\s+", " ");
    }

    /** Garde seulement les chiffres : "+223 70 00 00 00" devient "22370000000". */
    static String chiffres(String texte) {
        if (texte == null) {
            return "";
        }
        return texte.replaceAll("\\D", "");
    }
}
