package ml.horoncouture.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Un paiement reçu pour une commande (acompte ou solde).
 * Le montant est en FCFA (nombre entier).
 *
 * La table s'appelle "paiements" : l'ancienne table "paiement" de la
 * version 1 n'est pas touchée.
 */
@Entity
@Table(name = "paiements")
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "commande_id", nullable = false)
    private Commande commande;

    @Column(nullable = false)
    private long montant;

    @Column(nullable = false)
    private LocalDate datePaiement;

    /** Gardé en texte simple dans la base, pour pouvoir ajouter des modes plus tard. */
    @Column(name = "mode_paiement", nullable = false, length = 30)
    private String modePaiement;

    /** Numéro de transaction (Orange Money, Moov Money...). Facultatif. */
    @Column(length = 100)
    private String reference;

    public Paiement() {
    }

    public Long getId() {
        return id;
    }

    public Commande getCommande() {
        return commande;
    }

    public void setCommande(Commande commande) {
        this.commande = commande;
    }

    public long getMontant() {
        return montant;
    }

    public void setMontant(long montant) {
        this.montant = montant;
    }

    public LocalDate getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(LocalDate datePaiement) {
        this.datePaiement = datePaiement;
    }

    public ModePaiement getModePaiement() {
        return modePaiement == null ? null : ModePaiement.valueOf(modePaiement);
    }

    public void setModePaiement(ModePaiement modePaiement) {
        this.modePaiement = modePaiement == null ? null : modePaiement.name();
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }
}
