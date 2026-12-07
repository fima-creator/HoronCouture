package ml.horoncouture.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Outils pour écrire les montants et les dates de façon lisible.
 * Exemple : 50000 devient "50 000 FCFA" et 2026-12-06 devient "06/12/2026".
 */
public final class Format {

    private static final DateTimeFormatter FORMAT_DATE =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Espace insécable : le nombre ne se coupe pas à la fin d'une ligne. */
    private static final char ESPACE = ' ';

    private Format() {
    }

    /** 1234567 devient "1 234 567" (sans l'unité). */
    public static String nombre(long valeur) {
        String chiffres = Long.toString(Math.abs(valeur));
        StringBuilder resultat = new StringBuilder();

        int compteur = 0;
        for (int i = chiffres.length() - 1; i >= 0; i--) {
            if (compteur > 0 && compteur % 3 == 0) {
                resultat.append(ESPACE);
            }
            resultat.append(chiffres.charAt(i));
            compteur++;
        }

        if (valeur < 0) {
            resultat.append('-');
        }
        return resultat.reverse().toString();
    }

    /** 50000 devient "50 000 FCFA". */
    public static String fcfa(long montant) {
        return nombre(montant) + ESPACE + "FCFA";
    }

    /** Une date en jour/mois/année. Une date vide donne un texte vide. */
    public static String date(LocalDate date) {
        return date == null ? "" : date.format(FORMAT_DATE);
    }
}
