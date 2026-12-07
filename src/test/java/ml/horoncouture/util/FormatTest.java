package ml.horoncouture.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Teste l'écriture des montants et des dates. */
class FormatTest {

    // Espace insécable utilisé entre les groupes de chiffres
    private static final String E = " ";

    @Test
    void nombresPetitsSansEspace() {
        assertEquals("0", Format.nombre(0));
        assertEquals("7", Format.nombre(7));
        assertEquals("999", Format.nombre(999));
    }

    @Test
    void nombresGrandsParGroupesDeTrois() {
        assertEquals("1" + E + "000", Format.nombre(1_000));
        assertEquals("50" + E + "000", Format.nombre(50_000));
        assertEquals("123" + E + "456", Format.nombre(123_456));
        assertEquals("1" + E + "234" + E + "567", Format.nombre(1_234_567));
    }

    @Test
    void nombresNegatifs() {
        assertEquals("-1" + E + "500", Format.nombre(-1_500));
    }

    @Test
    void montantEnFcfa() {
        assertEquals("50" + E + "000" + E + "FCFA", Format.fcfa(50_000));
        assertEquals("0" + E + "FCFA", Format.fcfa(0));
    }

    @Test
    void dateEnJourMoisAnnee() {
        assertEquals("06/12/2026", Format.date(LocalDate.of(2026, 12, 6)));
        assertEquals("", Format.date(null));
    }
}
