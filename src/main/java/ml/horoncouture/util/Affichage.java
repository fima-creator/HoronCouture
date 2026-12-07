package ml.horoncouture.util;

import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Permet d'utiliser Format dans les pages HTML :
 * ${@fmt.fcfa(commande.prix)} et ${@fmt.date(commande.dateLivraison)}
 */
@Component("fmt")
public class Affichage {

    public String fcfa(long montant) {
        return Format.fcfa(montant);
    }

    public String nombre(long valeur) {
        return Format.nombre(valeur);
    }

    public String date(LocalDate date) {
        return Format.date(date);
    }
}
