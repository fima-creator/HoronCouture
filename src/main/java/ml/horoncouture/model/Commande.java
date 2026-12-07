package ml.horoncouture.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Une commande de vêtement, liée à un vrai client.
 * Les prix sont en FCFA (nombres entiers : pas de centimes).
 *
 * La table s'appelle "commandes" : l'ancienne table "commande" de la
 * version 1 n'est pas touchée.
 */
@Entity
@Table(name = "commandes")
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(nullable = false, length = 100)
    private String typeVetement;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false)
    private long prix;

    @Column(nullable = false)
    private LocalDate dateCommande;

    @Column(nullable = false)
    private LocalDate dateLivraison;

    /**
     * Gardé en texte simple dans la base (et non en type "enum") :
     * on pourra ajouter de nouveaux statuts plus tard sans changer la base.
     */
    @Column(name = "statut", nullable = false, length = 30)
    private String statut = StatutCommande.EN_ATTENTE.name();

    @OneToMany(mappedBy = "commande", fetch = FetchType.EAGER)
    private List<Paiement> paiements = new ArrayList<>();

    public Commande() {
    }

    // ---------- Calculs d'argent (automatiques) ----------

    /** Somme de tous les paiements déjà reçus pour cette commande. */
    public long getTotalPaye() {
        long total = 0;
        for (Paiement paiement : paiements) {
            total += paiement.getMontant();
        }
        return total;
    }

    /** Ce que le client doit encore payer. */
    public long getResteAPayer() {
        return prix - getTotalPaye();
    }

    public EtatPaiement getEtatPaiement() {
        long paye = getTotalPaye();
        if (paye <= 0) {
            return EtatPaiement.NON_PAYE;
        }
        if (paye >= prix) {
            return EtatPaiement.PAYE;
        }
        return EtatPaiement.PARTIEL;
    }

    /** Vrai si la date de livraison est passée et que la commande n'est pas terminée. */
    public boolean enRetard(LocalDate aujourdhui) {
        return dateLivraison != null
                && !getStatut().estCloture()
                && dateLivraison.isBefore(aujourdhui);
    }

    /** Ajoute un paiement des deux côtés (la commande et le paiement). */
    public void ajouterPaiement(Paiement paiement) {
        paiement.setCommande(this);
        paiements.add(paiement);
    }

    public void retirerPaiement(Paiement paiement) {
        paiements.remove(paiement);
    }

    // ---------- Accesseurs ----------

    public Long getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public String getTypeVetement() {
        return typeVetement;
    }

    public void setTypeVetement(String typeVetement) {
        this.typeVetement = typeVetement;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public long getPrix() {
        return prix;
    }

    public void setPrix(long prix) {
        this.prix = prix;
    }

    public LocalDate getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(LocalDate dateCommande) {
        this.dateCommande = dateCommande;
    }

    public LocalDate getDateLivraison() {
        return dateLivraison;
    }

    public void setDateLivraison(LocalDate dateLivraison) {
        this.dateLivraison = dateLivraison;
    }

    public StatutCommande getStatut() {
        return StatutCommande.valueOf(statut);
    }

    public void setStatut(StatutCommande statut) {
        this.statut = statut.name();
    }

    public List<Paiement> getPaiements() {
        return paiements;
    }
}
