
package engins;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import monde.Carte;
import monde.CorpsCeleste;
import monde.TypeTerrain;
import monde.Zone;

class DroneTest {

    @Test
    void nouveauDroneEstDisponible() {
        Drone drone = new Drone(
            1, "Space X", new Position(0, 0)
        );

        assertEquals(EtatEngin.DISPONIBLE, drone.getEtat());
    }

    @Test
    void droneNePeutPasVolerSansAtmosphere() {
        Drone drone = new Drone(
            1, "Space X", new Position(0, 0)
        );

        CorpsCeleste lune = creerCorps("Lune", false);

        assertFalse(drone.peutOperer(lune));
    }

    @Test
    void dronePeutVolerAvecAtmosphere() {
        Drone drone = new Drone(
            1, "Space X", new Position(0, 0)
        );

        CorpsCeleste mars = creerCorps("Mars", true);

        assertTrue(drone.peutOperer(mars));
    }

    @Test
    void cartographieInterditeHorsMission() {
        Drone drone = new Drone(
            1, "Space X", new Position(0, 0)
        );

        Zone zone = creerZone();

        assertThrows(IllegalStateException.class, () -> {
            drone.cartographier(zone);
        });
    }

    @Test
    void dronePeutCartographierPendantUneMission() {
        Drone drone = new Drone(
            1, "Ingenuity", new Position(0, 0)
        );

        Zone zone = creerZone();

        drone.affecter();
        drone.cartographier(zone);

        assertTrue(zone.estCartographiee());
        assertTrue(zone.estExploree());
    }

    private Zone creerZone() {
        return new Zone(0, 0, TypeTerrain.PLAINE, 5);
    }

    private CorpsCeleste creerCorps(String nom, boolean atmosphere) {
        Zone zone = creerZone();
        Carte carte = new Carte(1, 1, List.of(zone));

        return new CorpsCeleste(nom, atmosphere, carte);
    }
}
