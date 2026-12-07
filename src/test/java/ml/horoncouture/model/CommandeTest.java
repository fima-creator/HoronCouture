package ml.horoncouture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Teste les calculs d'argent d'une commande (sans base de données). */
class CommandeTest {

    private Commande commandeDe(long prix) {
        Commande commande = new Commande();
        commande.setPrix(prix);
        return commande;
    }

    private Paiement paiementDe(long montant) {
        Paiement paiement = new Paiement();
        paiement.setMontant(montant);
        return paiement;
    }

    @Test
    void sansPaiementToutResteAPayer() {
        Commande commande = commandeDe(50_000);

        assertEquals(0, commande.getTotalPaye());
        assertEquals(50_000, commande.getResteAPayer());
        assertEquals(EtatPaiement.NON_PAYE, commande.getEtatPaiement());
    }

    @Test
    void unAcompteDonneUnPaiementPartiel() {
        Commande commande = commandeDe(50_000);
        commande.ajouterPaiement(paiementDe(20_000));

        assertEquals(20_000, commande.getTotalPaye());
        assertEquals(30_000, commande.getResteAPayer());
        assertEquals(EtatPaiement.PARTIEL, commande.getEtatPaiement());
    }

    @Test
    void plusieursPaiementsSAdditionnent() {
        Commande commande = commandeDe(50_000);
        commande.ajouterPaiement(paiementDe(20_000));
        commande.ajouterPaiement(paiementDe(30_000));

        assertEquals(50_000, commande.getTotalPaye());
        assertEquals(0, commande.getResteAPayer());
        assertEquals(EtatPaiement.PAYE, commande.getEtatPaiement());
    }

    @Test
    void ajouterUnPaiementLieLePaiementALaCommande() {
        Commande commande = commandeDe(10_000);
        Paiement paiement = paiementDe(1_000);

        commande.ajouterPaiement(paiement);

        assertTrue(paiement.getCommande() == commande);
        assertEquals(1, commande.getPaiements().size());
    }

    @Test
    void retirerUnPaiementRendLArgent() {
        Commande commande = commandeDe(50_000);
        Paiement paiement = paiementDe(20_000);
        commande.ajouterPaiement(paiement);

        commande.retirerPaiement(paiement);

        assertEquals(50_000, commande.getResteAPayer());
        assertEquals(EtatPaiement.NON_PAYE, commande.getEtatPaiement());
    }

    @Test
    void uneCommandeEnRetardEstDetectee() {
        Commande commande = commandeDe(10_000);
        commande.setDateLivraison(LocalDate.of(2026, 12, 1));
        commande.setStatut(StatutCommande.EN_COURS);

        assertTrue(commande.enRetard(LocalDate.of(2026, 12, 6)));
        assertFalse(commande.enRetard(LocalDate.of(2026, 12, 1)));
        assertFalse(commande.enRetard(LocalDate.of(2026, 11, 30)));
    }

    @Test
    void uneCommandeLivreeOuAnnuleeNEstJamaisEnRetard() {
        Commande commande = commandeDe(10_000);
        commande.setDateLivraison(LocalDate.of(2026, 12, 1));
        LocalDate aujourdhui = LocalDate.of(2026, 12, 6);

        commande.setStatut(StatutCommande.LIVREE);
        assertFalse(commande.enRetard(aujourdhui));

        commande.setStatut(StatutCommande.ANNULEE);
        assertFalse(commande.enRetard(aujourdhui));
    }
}
