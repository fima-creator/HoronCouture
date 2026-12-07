package ml.horoncouture.service;

/** Un client, une commande, un paiement ou une fiche n'existe pas. */
public class IntrouvableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public IntrouvableException(String message) {
        super(message);
    }
}
