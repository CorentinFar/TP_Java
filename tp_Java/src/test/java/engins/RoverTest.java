
package engins;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Random;

import org.junit.jupiter.api.Test;

import monde.TypeTerrain;
import monde.Zone;

class RoverTest {

    @Test
    void nouveauRoverEstDisponible() {
        Rover rover = new Rover(
            1, "Andromeda", new Position(0, 0)
        );

        assertEquals(EtatEngin.DISPONIBLE, rover.getEtat());
    }

    @Test
    void deplacementInterditHorsMission() {
        Rover rover = new Rover(
            1, "Andromeda", new Position(0, 0)
        );

        assertThrows(IllegalStateException.class, () -> {
            rover.seDeplacer(new Position(2, 3));
        });
    }

    @Test
    void roverDeplacementUneMission() {
        Rover rover = new Rover(
            1, "Andromeda", new Position(0, 0)
        );

        rover.affecter();
        rover.seDeplacer(new Position(2, 3));

        assertEquals(2, rover.getPosition().getX());
        assertEquals(3, rover.getPosition().getY());
    }

    @Test
    void roverNePeutPasEtreAffecteDeuxFois() {
        Rover rover = new Rover(
            1, "Andromeda", new Position(0, 0)
        );

        rover.affecter();

        assertThrows(IllegalStateException.class, () -> {
            rover.affecter();
        });
    }

    @Test
    void roverEnPanneEstRepare() {
        Rover rover = new Rover(
            1, "Andromeda", new Position(0, 0)
        );

        rover.affecter();
        rover.terminerMission(true);

        assertEquals(EtatEngin.EN_PANNE, rover.getEtat());

        rover.remettreEnService();

        assertEquals(EtatEngin.DISPONIBLE, rover.getEtat());
    }

    @Test
    void roverPrelevementPendantUneMission() {
        Rover rover = new Rover(
            1, "Andromeda", new Position(0, 0),
            new Random(42)
        );

        Zone zone = new Zone(
            0, 0, TypeTerrain.PLAINE, 5
        );

        rover.affecter();

        Echantillon resultat = rover.prelever(zone);

        assertNotNull(resultat);
        assertTrue(resultat.getMasse() > 0);
        assertTrue(resultat.getMasse() <= 10);
        assertNotNull(zone.getEchantillon());
        assertTrue(zone.estExploree());
    }
}
