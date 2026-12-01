
package monde;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import engins.Echantillon;

class ZoneTest {

    @Test
    void nouvelleZoneNestPasExploree() {
        Zone zone = creerZone();

        assertFalse(zone.estExploree());
        assertFalse(zone.estCartographiee());
        assertNull(zone.getEchantillon());
    }

    @Test
    void dronePeutCartographierUneZone() {
        Zone zone = creerZone();

        zone.marquerExplore(TypeEngin.DRONE);

        assertTrue(zone.estCartographiee());
        assertTrue(zone.estExploree());
    }

    @Test
    void droneNePeutPasCartographierDeuxFoisLaMemeZone() {
        Zone zone = creerZone();

        zone.marquerExplore(TypeEngin.DRONE);

        assertThrows(IllegalStateException.class, () -> {
            zone.marquerExplore(TypeEngin.DRONE);
        });
    }

    @Test
    void roverPeutPreleverUnEchantillon() {
        Zone zone = creerZone();
        Echantillon echantillon =
                new Echantillon(TypeEchantillon.ROCHE, 2.5);

        zone.enregistrerPrelevement(echantillon);

        assertSame(echantillon, zone.getEchantillon());
        assertTrue(zone.estExploree());
        assertFalse(zone.estExplorable(TypeEngin.ROVER));
    }

    @Test
    void roverNePeutPasPreleverDeuxFois() {
        Zone zone = creerZone();

        zone.enregistrerPrelevement(
                new Echantillon(TypeEchantillon.ROCHE, 2.5)
        );

        assertThrows(IllegalStateException.class, () -> {
            zone.enregistrerPrelevement(
                    new Echantillon(TypeEchantillon.GLACE, 3.0)
            );
        });
    }

    @Test
    void roverNePeutPasExplorerUneZoneDejaPrelevee() {
        Zone zone = creerZone();

        zone.enregistrerPrelevement(
                new Echantillon(TypeEchantillon.ROCHE, 2.5)
        );

        assertThrows(IllegalStateException.class, () -> {
            zone.marquerExplore(TypeEngin.ROVER);
        });
    }

    @Test
    void droneEtRoverPeuventExplorerLaMemeZone() {
        Zone zone = creerZone();

        zone.marquerExplore(TypeEngin.DRONE);

        assertTrue(zone.estExplorable(TypeEngin.ROVER));

        zone.enregistrerPrelevement(
                new Echantillon(TypeEchantillon.ROCHE, 2.5)
        );

        assertTrue(zone.estCartographiee());
        assertFalse(zone.estExplorable(TypeEngin.DRONE));
        assertFalse(zone.estExplorable(TypeEngin.ROVER));
    }

    private Zone creerZone() {
        return new Zone(0, 0, TypeTerrain.PLAINE, 5);
    }
}
