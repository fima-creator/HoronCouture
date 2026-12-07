package ml.horoncouture.service;

/**
 * Une règle de l'atelier n'est pas respectée
 * (exemple : payer plus que le prix de la commande).
 * Le message est écrit pour être montré à l'utilisateur.
 */
public class RegleMetierException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegleMetierException(String message) {
        super(message);
    }
}
