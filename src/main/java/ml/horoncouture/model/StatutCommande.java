package ml.horoncouture.model;

/**
 * Les étapes d'une commande.
 * (La version 3 ajoutera le détail de la production : coupe, couture, essayage.)
 */
public enum StatutCommande {

    EN_ATTENTE("En attente"),
    EN_COURS("En cours"),
    TERMINEE("Terminée"),
    LIVREE("Livrée"),
    ANNULEE("Annulée");

    private final String libelle;

    StatutCommande(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    /** Une commande livrée ou annulée n'est plus à faire. */
    public boolean estCloture() {
        return this == LIVREE || this == ANNULEE;
    }
}
