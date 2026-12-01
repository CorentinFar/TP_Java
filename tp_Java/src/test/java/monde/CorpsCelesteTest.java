
package monde;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

class CorpsCelesteTest {

    private Carte creerCarte() {
        Zone zone = new Zone(0, 0, TypeTerrain.PLAINE, 5);
        return new Carte(1, 1, List.of(zone));
    }

    @Test
    void creationCorpsCelesteValide() {
        Carte carte = creerCarte();

        CorpsCeleste corps = new CorpsCeleste("Mars", true, carte);

        assertEquals("Mars", corps.getNom());
        assertTrue(corps.possedeAtmosphere());
        assertSame(carte, corps.getCarte());
    }

    @Test
    void nomNullRefuse() {
        assertThrows(IllegalArgumentException.class, () ->
            new CorpsCeleste(null, true, creerCarte())
        );
    }

    @Test
    void nomVideRefuse() {
        assertThrows(IllegalArgumentException.class, () ->
            new CorpsCeleste("", true, creerCarte())
        );
    }

    @Test
    void nomComposeUniquementDespicesRefuse() {
        assertThrows(IllegalArgumentException.class, () ->
            new CorpsCeleste("   ", true, creerCarte())
        );
    }

    @Test
    void carteNullRefusee() {
        assertThrows(NullPointerException.class, () ->
            new CorpsCeleste("Mars", true, null)
        );
    }

    @Test
    void corpsCelesteSansAtmosphere() {
        CorpsCeleste corps = new CorpsCeleste(
            "Lune", false, creerCarte()
        );

        assertFalse(corps.possedeAtmosphere());
    }

    @Test
    void tauxExplorationInitialEgalZero() {
        CorpsCeleste corps = new CorpsCeleste(
            "Mars", true, creerCarte()
        );

        assertEquals(0.0, corps.calculerTauxExploration());
    }

    @Test
    void tauxExplorationApresExplorationEgalCent() {
        Carte carte = creerCarte();
        CorpsCeleste corps = new CorpsCeleste("Mars", true, carte);

        carte.getZone(0, 0).marquerExplore(TypeEngin.DRONE);

        assertEquals(100.0, corps.calculerTauxExploration());
    }
}
