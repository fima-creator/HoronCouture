package ml.horoncouture.service;

import ml.horoncouture.model.Client;
import ml.horoncouture.model.Commande;
import ml.horoncouture.model.EtatPaiement;
import ml.horoncouture.model.ModePaiement;
import ml.horoncouture.model.Paiement;
import ml.horoncouture.model.StatutCommande;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test complet du fonctionnement de l'atelier avec une vraie base
 * (en mémoire) : clients, commandes, paiements et leurs règles.
 * Chaque test est annulé à la fin : la base reste propre.
 */
@SpringBootTest
@Transactional
class GestionAtelierTest {

    private static final LocalDate AUJOURDHUI = LocalDate.now();

    @Autowired
    private ClientService clientService;

    @Autowired
    private CommandeService commandeService;

    @Autowired
    private PaiementService paiementService;

    private Client nouveauClient() {
        return clientService.creer("Amadou Traoré", "70 00 00 00", "Bamako");
    }

    private Commande nouvelleCommande(Client client, long prix) {
        return commandeService.creer(
                client.getId(), "Boubou", null, prix,
                AUJOURDHUI, AUJOURDHUI.plusDays(7));
    }

    // ---------- Clients ----------

    @Test
    void unClientEstEnregistreEtNettoye() {
        Client client = clientService.creer("  Fatoumata   Diarra ", "76 12 34 56", "  ");

        assertNotNull(client.getId());
        assertEquals("Fatoumata Diarra", client.getNom());
        assertNull(client.getAdresse());
    }

    @Test
    void nomEtTelephoneSontObligatoires() {
        assertThrows(RegleMetierException.class,
                () -> clientService.creer("  ", "70 00 00 00", null));
        assertThrows(RegleMetierException.class,
                () -> clientService.creer("Amadou", "", null));
        assertThrows(RegleMetierException.class,
                () -> clientService.creer("Amadou", "123", null));
    }

    @Test
    void onRefuseLeMemeClientDeuxFois() {
        nouveauClient();

        assertThrows(RegleMetierException.class,
                () -> clientService.creer("amadou TRAORE", "70000000", null));

        // Même nom mais un autre téléphone : c'est une autre personne
        Client autre = clientService.creer("Amadou Traoré", "66 11 22 33", null);
        assertNotNull(autre.getId());
    }

    @Test
    void modifierUnClientChangeSesInformations() {
        Client client = nouveauClient();

        clientService.modifier(client.getId(), "Amadou Traoré Sidibé", "70 00 00 01", "Kati");

        Client relu = clientService.trouver(client.getId());
        assertEquals("Amadou Traoré Sidibé", relu.getNom());
        assertEquals("Kati", relu.getAdresse());
    }

    @Test
    void laRechercheIgnoreAccentsMajusculesEtEspaces() {
        Client client = nouveauClient();

        List<Client> parNom = clientService.lister("traore");
        List<Client> parTelephone = clientService.lister("7000 00");
        List<Client> aucun = clientService.lister("zzzz");

        assertTrue(parNom.stream().anyMatch(c -> c.getId().equals(client.getId())));
        assertTrue(parTelephone.stream().anyMatch(c -> c.getId().equals(client.getId())));
        assertTrue(aucun.isEmpty());
    }

    @Test
    void unClientInconnuDonneUneErreurClaire() {
        assertThrows(IntrouvableException.class, () -> clientService.trouver(987_654L));
    }

    // ---------- Commandes ----------

    @Test
    void uneCommandeEstLieeAUnVraiClient() {
        Client client = nouveauClient();

        Commande commande = nouvelleCommande(client, 50_000);

        assertNotNull(commande.getId());
        assertEquals(client.getId(), commande.getClient().getId());
        assertEquals(StatutCommande.EN_ATTENTE, commande.getStatut());
    }

    @Test
    void lesReglesDePrixEtDeDatesSontControlees() {
        Client client = nouveauClient();
        Long id = client.getId();

        assertThrows(RegleMetierException.class, () -> commandeService.creer(
                id, "Boubou", null, 0, AUJOURDHUI, AUJOURDHUI.plusDays(3)));
        assertThrows(RegleMetierException.class, () -> commandeService.creer(
                id, "Boubou", null, 10_000, AUJOURDHUI, AUJOURDHUI.minusDays(1)));
        assertThrows(RegleMetierException.class, () -> commandeService.creer(
                id, "  ", null, 10_000, AUJOURDHUI, AUJOURDHUI.plusDays(3)));
        assertThrows(RegleMetierException.class, () -> commandeService.creer(
                null, "Boubou", null, 10_000, AUJOURDHUI, AUJOURDHUI.plusDays(3)));
        assertThrows(RegleMetierException.class, () -> commandeService.creer(
                987_654L, "Boubou", null, 10_000, AUJOURDHUI, AUJOURDHUI.plusDays(3)));
    }

    @Test
    void leStatutDUneCommandePeutChanger() {
        Commande commande = nouvelleCommande(nouveauClient(), 50_000);

        commandeService.changerStatut(commande.getId(), StatutCommande.EN_COURS);

        assertEquals(StatutCommande.EN_COURS,
                commandeService.trouver(commande.getId()).getStatut());
    }

    // ---------- Paiements ----------

    @Test
    void leResteAPayerEstCalculeEtLeSurpaiementRefuse() {
        Commande commande = nouvelleCommande(nouveauClient(), 50_000);
        Long id = commande.getId();

        paiementService.enregistrer(id, 20_000, AUJOURDHUI, ModePaiement.ESPECES, null);

        assertEquals(30_000, commande.getResteAPayer());
        assertEquals(EtatPaiement.PARTIEL, commande.getEtatPaiement());

        // Plus que le reste à payer : refusé
        assertThrows(RegleMetierException.class, () -> paiementService.enregistrer(
                id, 40_000, AUJOURDHUI, ModePaiement.ESPECES, null));

        paiementService.enregistrer(id, 30_000, AUJOURDHUI, ModePaiement.ORANGE_MONEY, "OM123");

        assertEquals(0, commande.getResteAPayer());
        assertEquals(EtatPaiement.PAYE, commande.getEtatPaiement());

        // Déjà payée en entier : plus de paiement
        assertThrows(RegleMetierException.class, () -> paiementService.enregistrer(
                id, 1_000, AUJOURDHUI, ModePaiement.ESPECES, null));
    }

    @Test
    void lesPaiementsInvalidesSontRefuses() {
        Commande commande = nouvelleCommande(nouveauClient(), 50_000);
        Long id = commande.getId();

        assertThrows(RegleMetierException.class, () -> paiementService.enregistrer(
                id, 0, AUJOURDHUI, ModePaiement.ESPECES, null));
        assertThrows(RegleMetierException.class, () -> paiementService.enregistrer(
                id, -500, AUJOURDHUI, ModePaiement.ESPECES, null));
        assertThrows(RegleMetierException.class, () -> paiementService.enregistrer(
                id, 1_000, AUJOURDHUI.plusDays(2), ModePaiement.ESPECES, null));
        assertThrows(RegleMetierException.class, () -> paiementService.enregistrer(
                id, 1_000, AUJOURDHUI, null, null));
        assertThrows(RegleMetierException.class, () -> paiementService.enregistrer(
                987_654L, 1_000, AUJOURDHUI, ModePaiement.ESPECES, null));
    }

    @Test
    void uneCommandePayeeSortDeLaListeDesCommandesAPayer() {
        Commande commande = nouvelleCommande(nouveauClient(), 10_000);
        Long id = commande.getId();

        assertTrue(paiementService.commandesAPayer().stream()
                .anyMatch(c -> c.getId().equals(id)));

        paiementService.enregistrer(id, 10_000, AUJOURDHUI, ModePaiement.ESPECES, null);

        assertTrue(paiementService.commandesAPayer().stream()
                .noneMatch(c -> c.getId().equals(id)));
    }

    @Test
    void supprimerUnPaiementRendLArgentAPayer() {
        Commande commande = nouvelleCommande(nouveauClient(), 50_000);
        Paiement paiement = paiementService.enregistrer(
                commande.getId(), 20_000, AUJOURDHUI, ModePaiement.ESPECES, null);

        paiementService.supprimer(paiement.getId());

        assertEquals(50_000, commande.getResteAPayer());
    }

    // ---------- Suppressions sans danger ----------

    @Test
    void onNeSupprimePasUneCommandeQuiADesPaiements() {
        Commande commande = nouvelleCommande(nouveauClient(), 50_000);
        Long id = commande.getId();
        Paiement paiement = paiementService.enregistrer(
                id, 20_000, AUJOURDHUI, ModePaiement.ESPECES, null);

        assertThrows(RegleMetierException.class, () -> commandeService.supprimer(id));

        // Après avoir supprimé le paiement, on peut supprimer la commande
        paiementService.supprimer(paiement.getId());
        commandeService.supprimer(id);

        assertThrows(IntrouvableException.class, () -> commandeService.trouver(id));
    }

    @Test
    void onNeSupprimePasUnClientQuiADesCommandes() {
        Client client = nouveauClient();
        nouvelleCommande(client, 50_000);

        assertThrows(RegleMetierException.class,
                () -> clientService.supprimer(client.getId()));
    }

    @Test
    void unClientSansHistoriquePeutEtreSupprime() {
        Client client = nouveauClient();
        Long id = client.getId();

        clientService.supprimer(id);

        assertThrows(IntrouvableException.class, () -> clientService.trouver(id));
    }

    @Test
    void uneCommandeAvecPaiementsNePeutPasEtreAnnulee() {
        Commande commande = nouvelleCommande(nouveauClient(), 50_000);
        Long id = commande.getId();
        paiementService.enregistrer(id, 20_000, AUJOURDHUI, ModePaiement.ESPECES, null);

        assertThrows(RegleMetierException.class,
                () -> commandeService.changerStatut(id, StatutCommande.ANNULEE));
    }

    @Test
    void uneCommandeAnnuleeNeRecoitPlusDePaiement() {
        Commande commande = nouvelleCommande(nouveauClient(), 50_000);
        Long id = commande.getId();
        commandeService.changerStatut(id, StatutCommande.ANNULEE);

        assertThrows(RegleMetierException.class, () -> paiementService.enregistrer(
                id, 1_000, AUJOURDHUI, ModePaiement.ESPECES, null));
    }

    @Test
    void lePrixNePeutPasEtreSousLeMontantDejaPaye() {
        Commande commande = nouvelleCommande(nouveauClient(), 50_000);
        Long id = commande.getId();
        Long clientId = commande.getClient().getId();
        paiementService.enregistrer(id, 20_000, AUJOURDHUI, ModePaiement.ESPECES, null);

        assertThrows(RegleMetierException.class, () -> commandeService.modifier(
                id, clientId, "Boubou", null, 15_000,
                AUJOURDHUI, AUJOURDHUI.plusDays(7)));

        Commande modifiee = commandeService.modifier(
                id, clientId, "Boubou", null, 60_000,
                AUJOURDHUI, AUJOURDHUI.plusDays(7));
        assertEquals(40_000, modifiee.getResteAPayer());
    }
}
