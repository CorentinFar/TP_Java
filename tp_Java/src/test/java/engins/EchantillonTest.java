
package engins;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import monde.TypeEchantillon;

class EchantillonTest {

    @Test
    void creerEchantillonValide() {
        Echantillon echantillon =
                new Echantillon(TypeEchantillon.ROCHE, 2.5);

        assertEquals(TypeEchantillon.ROCHE, echantillon.getType());
        assertEquals(2.5, echantillon.getMasse());
    }
    
    @Test
    void refuserUneMasseNulle() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Echantillon(TypeEchantillon.ROCHE, 0);
        });
    }

    @Test
    void refuserUneMasseNegative() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Echantillon(TypeEchantillon.GLACE, -5);
        });
    }

    @Test
    void refuserUnTypeNull() {
        assertThrows(NullPointerException.class, () -> {
            new Echantillon(null, 2.5);
        });
    }
}
