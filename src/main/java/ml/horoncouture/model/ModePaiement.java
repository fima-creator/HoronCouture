package ml.horoncouture.model;

/** Les façons de payer acceptées par l'atelier. */
public enum ModePaiement {

    ESPECES("Espèces"),
    ORANGE_MONEY("Orange Money"),
    MOOV_MONEY("Moov Money"),
    AUTRE("Autre");

    private final String libelle;

    ModePaiement(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
