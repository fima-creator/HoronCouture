package ml.horoncouture.model;

/** Où en est le paiement d'une commande. Calculé automatiquement. */
public enum EtatPaiement {

    NON_PAYE("Non payé", "non-paye"),
    PARTIEL("Partiel", "partiel"),
    PAYE("Payé", "paye");

    private final String libelle;
    private final String code;

    EtatPaiement(String libelle, String code) {
        this.libelle = libelle;
        this.code = code;
    }

    public String getLibelle() {
        return libelle;
    }

    /** Sert de nom de classe CSS pour la couleur de l'étiquette. */
    public String getCode() {
        return code;
    }
}
