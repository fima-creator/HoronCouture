package ml.horoncouture.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Teste les petits outils de ClientService (nettoyage, recherche). */
class ClientServiceOutilsTest {

    @Test
    void normaliserEnleveAccentsMajusculesEtEspaces() {
        assertEquals("amadou traore", ClientService.normaliser("  Amadou   TRAORÉ "));
        assertEquals("", ClientService.normaliser(null));
    }

    @Test
    void chiffresGardeSeulementLesChiffres() {
        assertEquals("22370000000", ClientService.chiffres("+223 70 00-00 00"));
        assertEquals("", ClientService.chiffres("abc"));
        assertEquals("", ClientService.chiffres(null));
    }

    @Test
    void nettoyerEnleveLesEspacesEnTrop() {
        assertEquals("Bamako Hamdallaye", ClientService.nettoyer("  Bamako   Hamdallaye "));
        assertEquals("", ClientService.nettoyer(null));
        assertEquals("", ClientService.nettoyer("   "));
    }
}
