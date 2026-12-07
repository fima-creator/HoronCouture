package ml.horoncouture.service;

import ml.horoncouture.model.Commande;
import ml.horoncouture.model.ModePaiement;
import ml.horoncouture.model.Paiement;
import ml.horoncouture.model.StatutCommande;
import ml.horoncouture.repository.CommandeRepository;
import ml.horoncouture.repository.PaiementRepository;
import ml.horoncouture.util.Format;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Les règles de gestion des paiements :
 * on ne peut pas payer plus que le reste à payer,
 * et le reste à payer est calculé automatiquement.
 */
@Service
@Transactional
public class PaiementService {

    static final int REFERENCE_MAX = 100;

    private final PaiementRepository paiementRepository;
    private final CommandeRepository commandeRepository;

    public PaiementService(
            PaiementRepository paiementRepository,
            CommandeRepository commandeRepository) {

        this.paiementRepository = paiementRepository;
        this.commandeRepository = commandeRepository;
    }

    /** Tous les paiements, les plus récents en premier. */
    @Transactional(readOnly = true)
    public List<Paiement> historique() {
        return paiementRepository.findAllByOrderByIdDesc();
    }

    /** Les commandes qui peuvent encore recevoir un paiement. */
    @Transactional(readOnly = true)
    public List<Commande> commandesAPayer() {

        List<Commande> resultat = new ArrayList<>();

        for (Commande commande : commandeRepository.findAllByOrderByIdDesc()) {
            if (commande.getStatut() != StatutCommande.ANNULEE
                    && commande.getResteAPayer() > 0) {
                resultat.add(commande);
            }
        }
        return resultat;
    }

    public Paiement enregistrer(
            Long commandeId,
            long montant,
            LocalDate datePaiement,
            ModePaiement modePaiement,
            String reference) {

        if (commandeId == null) {
            throw new RegleMetierException("Il faut choisir une commande.");
        }
        Commande commande = commandeRepository.findById(commandeId)
                .orElseThrow(() -> new RegleMetierException("La commande choisie n'existe pas."));

        if (commande.getStatut() == StatutCommande.ANNULEE) {
            throw new RegleMetierException(
                    "Cette commande est annulée : on ne peut pas enregistrer de paiement.");
        }

        if (modePaiement == null) {
            throw new RegleMetierException("Il faut choisir un mode de paiement.");
        }

        if (datePaiement == null) {
            throw new RegleMetierException("La date du paiement est obligatoire.");
        }
        if (datePaiement.isAfter(LocalDate.now())) {
            throw new RegleMetierException(
                    "La date du paiement ne peut pas être dans le futur.");
        }

        if (montant <= 0) {
            throw new RegleMetierException("Le montant doit être supérieur à zéro.");
        }

        long reste = commande.getResteAPayer();
        if (reste <= 0) {
            throw new RegleMetierException("Cette commande est déjà payée en entier.");
        }
        if (montant > reste) {
            throw new RegleMetierException(
                    "Le montant (" + Format.fcfa(montant)
                    + ") est plus grand que le reste à payer ("
                    + Format.fcfa(reste) + ").");
        }

        String referencePropre = ClientService.nettoyer(reference);
        if (referencePropre.length() > REFERENCE_MAX) {
            throw new RegleMetierException("Le numéro de transaction est trop long.");
        }

        Paiement paiement = new Paiement();
        paiement.setMontant(montant);
        paiement.setDatePaiement(datePaiement);
        paiement.setModePaiement(modePaiement);
        paiement.setReference(referencePropre.isEmpty() ? null : referencePropre);

        commande.ajouterPaiement(paiement);

        return paiementRepository.save(paiement);
    }

    /** Supprime un paiement (par exemple s'il y a une erreur de saisie). */
    public void supprimer(Long id) {

        Paiement paiement = paiementRepository.findById(id)
                .orElseThrow(() -> new IntrouvableException("Ce paiement n'existe pas."));

        Commande commande = paiement.getCommande();
        if (commande != null) {
            commande.retirerPaiement(paiement);
        }

        paiementRepository.delete(paiement);
    }
}
