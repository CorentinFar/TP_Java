
package monde;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

class CarteTest {

    private Zone creerZone(int x, int y) {
        return new Zone(x, y, TypeTerrain.PLAINE, 5);
    }

    @Test
    void creationCarteValide() {
        List<Zone> zones = List.of(
            creerZone(0, 0),
            creerZone(0, 1),
            creerZone(1, 0),
            creerZone(1, 1)
        );

        assertDoesNotThrow(() -> new Carte(2, 2, zones));
    }

    @Test
    void dimensionsNullesRefusees() {
        List<Zone> zones = List.of(creerZone(0, 0));

        assertThrows(IllegalArgumentException.class,
            () -> new Carte(0, 1, zones));
    }

    @Test
    void dimensionsNegativesRefusees() {
        List<Zone> zones = List.of(creerZone(0, 0));

        assertThrows(IllegalArgumentException.class,
            () -> new Carte(-1, 1, zones));
    }

    @Test
    void nombreDeZonesInsuffisantRefuse() {
        List<Zone> zones = List.of(
            creerZone(0, 0),
            creerZone(0, 1)
        );

        assertThrows(IllegalArgumentException.class,
            () -> new Carte(2, 2, zones));
    }

    @Test
    void nombreDeZonesExcessifRefuse() {
        List<Zone> zones = List.of(
            creerZone(0, 0),
            creerZone(0, 1),
            creerZone(1, 0),
            creerZone(1, 1),
            creerZone(2, 2)
        );

        assertThrows(IllegalArgumentException.class,
            () -> new Carte(2, 2, zones));
    }
}
