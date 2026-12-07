package ml.horoncouture.service;

import ml.horoncouture.model.Client;
import ml.horoncouture.model.Commande;
import ml.horoncouture.model.StatutCommande;
import ml.horoncouture.repository.ClientRepository;
import ml.horoncouture.repository.CommandeRepository;
import ml.horoncouture.util.Format;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Les règles de gestion des commandes :
 * client obligatoire, prix et dates contrôlés, statut, suppression sans danger.
 */
@Service
@Transactional
public class CommandeService {

    static final int VETEMENT_MAX = 100;
    static final int NOTES_MAX = 500;

    /** Protège contre une faute de frappe (un zéro de trop). */
    static final long PRIX_MAX = 50_000_000L;

    private final CommandeRepository commandeRepository;
    private final ClientRepository clientRepository;

    public CommandeService(
            CommandeRepository commandeRepository,
            ClientRepository clientRepository) {

        this.commandeRepository = commandeRepository;
        this.clientRepository = clientRepository;
    }

    /**
     * Liste les commandes, les plus récentes en premier.
     * On peut garder seulement un statut (statut = null : tous les statuts).
     */
    @Transactional(readOnly = true)
    public List<Commande> lister(StatutCommande statut) {

        List<Commande> toutes = commandeRepository.findAllByOrderByIdDesc();

        if (statut == null) {
            return toutes;
        }

        List<Commande> gardees = new ArrayList<>();
        for (Commande commande : toutes) {
            if (commande.getStatut() == statut) {
                gardees.add(commande);
            }
        }
        return gardees;
    }

    @Transactional(readOnly = true)
    public List<Commande> listerPourClient(Long clientId) {
        return commandeRepository.findByClientIdOrderByIdDesc(clientId);
    }

    @Transactional(readOnly = true)
    public Commande trouver(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new IntrouvableException("Cette commande n'existe pas."));
    }

    public Commande creer(
            Long clientId,
            String typeVetement,
            String notes,
            long prix,
            LocalDate dateCommande,
            LocalDate dateLivraison) {

        Commande commande = new Commande();
        commande.setStatut(StatutCommande.EN_ATTENTE);

        remplir(commande, clientId, typeVetement, notes, prix, dateCommande, dateLivraison);

        return commandeRepository.save(commande);
    }

    public Commande modifier(
            Long id,
            Long clientId,
            String typeVetement,
            String notes,
            long prix,
            LocalDate dateCommande,
            LocalDate dateLivraison) {

        Commande commande = trouver(id);

        remplir(commande, clientId, typeVetement, notes, prix, dateCommande, dateLivraison);

        return commandeRepository.save(commande);
    }

    public Commande changerStatut(Long id, StatutCommande nouveauStatut) {

        if (nouveauStatut == null) {
            throw new RegleMetierException("Le statut choisi n'existe pas.");
        }

        Commande commande = trouver(id);

        if (nouveauStatut == StatutCommande.ANNULEE
                && !commande.getPaiements().isEmpty()) {
            throw new RegleMetierException(
                    "Impossible d'annuler cette commande : elle a déjà des paiements. "
                    + "Supprimez d'abord les paiements (remboursement).");
        }

        commande.setStatut(nouveauStatut);
        return commandeRepository.save(commande);
    }

    /** On ne supprime pas une commande qui a des paiements : l'argent doit rester clair. */
    public void supprimer(Long id) {
        Commande commande = trouver(id);

        if (!commande.getPaiements().isEmpty()) {
            throw new RegleMetierException(
                    "Impossible de supprimer cette commande : elle a "
                    + commande.getPaiements().size() + " paiement(s). "
                    + "Supprimez d'abord les paiements, ou changez le statut en Annulée.");
        }

        commandeRepository.delete(commande);
    }

    // ---------- Contrôles ----------

    private void remplir(
            Commande commande,
            Long clientId,
            String typeVetement,
            String notes,
            long prix,
            LocalDate dateCommande,
            LocalDate dateLivraison) {

        if (clientId == null) {
            throw new RegleMetierException("Il faut choisir un client.");
        }
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RegleMetierException("Le client choisi n'existe pas."));

        String vetement = ClientService.nettoyer(typeVetement);
        if (vetement.isEmpty()) {
            throw new RegleMetierException("Le type de vêtement est obligatoire.");
        }
        if (vetement.length() > VETEMENT_MAX) {
            throw new RegleMetierException("Le type de vêtement est trop long.");
        }

        String notesPropres = ClientService.nettoyer(notes);
        if (notesPropres.length() > NOTES_MAX) {
            throw new RegleMetierException(
                    "Les notes sont trop longues (" + NOTES_MAX + " lettres au maximum).");
        }

        if (prix <= 0) {
            throw new RegleMetierException("Le prix doit être supérieur à zéro.");
        }
        if (prix > PRIX_MAX) {
            throw new RegleMetierException(
                    "Le prix est trop grand (maximum " + Format.fcfa(PRIX_MAX)
                    + "). Vérifiez le nombre de zéros.");
        }

        long dejaPaye = commande.getTotalPaye();
        if (prix < dejaPaye) {
            throw new RegleMetierException(
                    "Le prix ne peut pas être plus petit que ce qui est déjà payé ("
                    + Format.fcfa(dejaPaye) + ").");
        }

        if (dateCommande == null) {
            throw new RegleMetierException("La date de commande est obligatoire.");
        }
        if (dateLivraison == null) {
            throw new RegleMetierException("La date de livraison est obligatoire.");
        }
        if (dateLivraison.isBefore(dateCommande)) {
            throw new RegleMetierException(
                    "La date de livraison ne peut pas être avant la date de commande.");
        }

        commande.setClient(client);
        commande.setTypeVetement(vetement);
        commande.setNotes(notesPropres.isEmpty() ? null : notesPropres);
        commande.setPrix(prix);
        commande.setDateCommande(dateCommande);
        commande.setDateLivraison(dateLivraison);
    }
}
