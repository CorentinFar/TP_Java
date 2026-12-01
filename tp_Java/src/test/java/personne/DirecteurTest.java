
package personne;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import mission.Mission;
import monde.Carte;
import monde.CorpsCeleste;
import monde.TypeTerrain;
import monde.Zone;

class DirecteurTest {

    private Directeur creerDirecteur() {
        return new Directeur(
            1, "Durand", "Pierre", "0600000000",
            Genre.HOMME
        );
    }

    private Mission creerMission(String nom, long budget) {
        Zone zone = new Zone(0, 0, TypeTerrain.PLAINE, 5);
        Carte carte = new Carte(1, 1, List.of(zone));
        CorpsCeleste corps = new CorpsCeleste("Mars", true, carte);

        return new Mission(
            nom,
            corps,
            LocalDate.of(2026, 12, 1),
            budget,
            creerDirecteur()
        );
    }

    @Test
    void creationDirecteurValide() {
        Directeur directeur = creerDirecteur();

        assertEquals(1, directeur.getId());
        assertEquals("Durand", directeur.getNom());
        assertEquals("Pierre", directeur.getPrenom());
        assertEquals("Directeur", directeur.getRole());
    }

    @Test
    void budgetInitialEgalZero() {
        Directeur directeur = creerDirecteur();

        assertEquals(0, directeur.getBudget_tot());
    }

    @Test
    void ajouterMissionEnCours() {
        Directeur directeur = creerDirecteur();
        Mission mission = creerMission("Exploration Mars", 5000);

        directeur.ajouterMissionEnCours(mission);

        assertTrue(directeur.dirige(mission));
        assertEquals(1, directeur.getMissionEnCours().size());
    }

    @Test
    void ajouterDeuxFoisLaMemeMissionRefuse() {
        Directeur directeur = creerDirecteur();
        Mission mission = creerMission("Exploration Mars", 5000);

        directeur.ajouterMissionEnCours(mission);

        assertThrows(IllegalStateException.class, () ->
            directeur.ajouterMissionEnCours(mission)
        );
    }

    @Test
    void terminerMissionReussieAjouteBudget() {
        Directeur directeur = creerDirecteur();

        Mission mission = creerMission("Exploration Mars", 5000);

        directeur.ajouterMissionEnCours(mission);
        directeur.terminerMission(mission, true);

        assertEquals(5000, directeur.getBudget_tot());
        assertFalse(directeur.dirige(mission));
    }

    @Test
    void terminerMissionEchoueeNajoutePasBudget() {
        Directeur directeur = creerDirecteur();

        Mission mission = creerMission("Exploration Mars", 5000);

        directeur.ajouterMissionEnCours(mission);
        directeur.terminerMission(mission, false);

        assertEquals(0, directeur.getBudget_tot());
        assertFalse(directeur.dirige(mission));
    }

    @Test
    void terminerMissionNonDirigeeNaugmentePasBudget() {
        Directeur directeur = creerDirecteur();
        Mission mission = creerMission("Exploration Mars", 5000);

        directeur.terminerMission(mission, true);

        assertEquals(0, directeur.getBudget_tot());
    }

    @Test
    void missionsEnCoursNonModifiablesDepuisExterieur() {
        Directeur directeur = creerDirecteur();
        Mission mission = creerMission("Exploration Mars", 5000);

        directeur.ajouterMissionEnCours(mission);

        assertThrows(UnsupportedOperationException.class, () ->
            directeur.getMissionEnCours().clear()
        );
    }

@Test
void plusieursMissionsReussiesAdditionnentLesBudgets() {
    Directeur directeur = creerDirecteur();

    Mission mission1 = creerMission("Mission A", 5000);
    Mission mission2 = creerMission("Mission B", 3000);

    directeur.ajouterMissionEnCours(mission1);
    directeur.ajouterMissionEnCours(mission2);

    directeur.terminerMission(mission1, true);
    directeur.terminerMission(mission2, true);

    assertEquals(8000, directeur.getBudget_tot());
}

@Test
void missionEchoueeNeContribuePasAuBudgetTotal() {
    Directeur directeur = creerDirecteur();

    Mission mission1 = creerMission("Mission A", 5000);
    Mission mission2 = creerMission("Mission B", 3000);

    directeur.ajouterMissionEnCours(mission1);
    directeur.ajouterMissionEnCours(mission2);

    directeur.terminerMission(mission1, true);
    directeur.terminerMission(mission2, false);

    assertEquals(5000, directeur.getBudget_tot());
}

@Test
void terminerMissionDeuxFoisNeDoublePasLeBudget() {
    Directeur directeur = creerDirecteur();
    Mission mission = creerMission("Mission A", 5000);

    directeur.ajouterMissionEnCours(mission);

    directeur.terminerMission(mission, true);
    directeur.terminerMission(mission, true);

    assertEquals(5000, directeur.getBudget_tot());
}

@Test
void missionsEnCoursContientUniquementLesMissionsActives() {
    Directeur directeur = creerDirecteur();

    Mission mission1 = creerMission("Mission A", 5000);
    Mission mission2 = creerMission("Mission B", 3000);

    directeur.ajouterMissionEnCours(mission1);
    directeur.ajouterMissionEnCours(mission2);

    directeur.terminerMission(mission1, false);

    assertFalse(directeur.dirige(mission1));
    assertTrue(directeur.dirige(mission2));
    assertEquals(1, directeur.getMissionEnCours().size());
}
}