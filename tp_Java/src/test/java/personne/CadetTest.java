
package personne;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

import org.junit.jupiter.api.Test;

class CadetTest {

    private Operateur creerOperateur() {
        return new Operateur(
            1, "Dupont", "Jean", "0600000000",
            Genre.HOMME,
            Set.of(Competence.Pilotage_de_rover)
        );
    }

    private Cadet creerCadet(Operateur tuteur) {
        return new Cadet(
            2, "Martin", "Paul", "0611111111",
            Genre.HOMME, tuteur
        );
    }
    

private mission.Mission creerMission() {
    monde.Zone zone = new monde.Zone(
        0, 0, monde.TypeTerrain.PLAINE, 5
    );

    monde.Carte carte = new monde.Carte(
        1, 1, java.util.List.of(zone)
    );

    monde.CorpsCeleste corps =
        new monde.CorpsCeleste("Mars", true, carte);

    Directeur directeur = new Directeur(
        10, "Durand", "Pierre", "0600000000",
        Genre.HOMME
    );

    return new mission.Mission(
        "Exploration Mars",
        corps,
        java.time.LocalDate.of(2026, 12, 1),
        5000,
        directeur
    );
}


    @Test
    void creationCadetValide() {
        Operateur tuteur = creerOperateur();
        Cadet cadet = creerCadet(tuteur);

        assertEquals(2, cadet.getId());
        assertEquals("Martin", cadet.getNom());
        assertEquals("Paul", cadet.getPrenom());
        assertSame(tuteur, cadet.getTuteur());
    }

    @Test
    void creationCadetSansTuteurRefusee() {
        assertThrows(NullPointerException.class, () ->
            new Cadet(
                2, "Martin", "Paul", "0611111111",
                Genre.HOMME, null
            )
        );
    }

    @Test
    void nouveauCadetPossedeZeroMissionReussie() {
        Cadet cadet = creerCadet(creerOperateur());

        assertEquals(0, cadet.getNb_reussi());
        assertFalse(cadet.estPromouvable());
    }

    @Test
    void roleCadetCorrect() {
        Cadet cadet = creerCadet(creerOperateur());

        assertEquals("Cadet", cadet.getRole());
    }

    @Test
    void missionReussieAugmenteLeCompteur() {
        Cadet cadet = creerCadet(creerOperateur());

        cadet.enregistrerMission(true);

        assertEquals(1, cadet.getNb_reussi());
    }

    @Test
    void missionEchoueeNaugmentePasLeCompteur() {
        Cadet cadet = creerCadet(creerOperateur());

        cadet.enregistrerMission(false);

        assertEquals(0, cadet.getNb_reussi());
    }

    @Test
    void troisMissionsReussiesRendentCadetPromouvable() {
        Cadet cadet = creerCadet(creerOperateur());

        cadet.enregistrerMission(true);
        cadet.enregistrerMission(true);
        cadet.enregistrerMission(true);

        assertEquals(3, cadet.getNb_reussi());
        assertTrue(cadet.estPromouvable());
    }

    @Test
    void changerTuteurMetAJourLesDeuxOperateurs() {
        Operateur ancien = creerOperateur();

        Operateur nouveau = new Operateur(
            3, "Durand", "Luc", "0622222222",
            Genre.HOMME,
            Set.of(Competence.Pilotage_de_drone)
        );

        Cadet cadet = creerCadet(ancien);

        cadet.changerTuteur(nouveau);

        assertSame(nouveau, cadet.getTuteur());
        assertFalse(ancien.getCadets().contains(cadet));
        assertTrue(nouveau.getCadets().contains(cadet));
    }

    @Test
    void changerTuteurAvecNullRefuse() {
        Operateur tuteur = creerOperateur();
        Cadet cadet = creerCadet(tuteur);

        assertThrows(NullPointerException.class, () ->
            cadet.changerTuteur(null)
        );

        assertSame(tuteur, cadet.getTuteur());
    }

    @Test
    void disponibiliteCadetDependDeSonTuteur() {
        Operateur tuteur = creerOperateur();
        Cadet cadet = creerCadet(tuteur);

        assertTrue(cadet.estDisponible());

        // On vérifie le cadet dépend bien de son tuteur.
        assertTrue(cadet.getMissionCourante() == null);
    }


@Test
void deuxMissionsReussiesNeSuffisentPasPourPromotion() {
    Operateur tuteur = creerOperateur();
    Cadet cadet = creerCadet(tuteur);

    cadet.enregistrerMission(true);
    cadet.enregistrerMission(true);

    assertFalse(cadet.estPromouvable());
}

@Test
void missionsEchoueesNeComptentPasPourPromotion() {
    Operateur tuteur = creerOperateur();
    Cadet cadet = creerCadet(tuteur);

    cadet.enregistrerMission(true);
    cadet.enregistrerMission(false);
    cadet.enregistrerMission(true);

    assertEquals(2, cadet.getNb_reussi());
    assertFalse(cadet.estPromouvable());
}

@Test
void cadetPartageDisponibiliteDeSonTuteur() {
    Operateur tuteur = creerOperateur();
    Cadet cadet = creerCadet(tuteur);

    assertTrue(cadet.estDisponible());

    mission.Mission mission = creerMission();

    tuteur.affecterA(mission);

    assertFalse(cadet.estDisponible());
    assertSame(mission, cadet.getMissionCourante());
}

@Test
void ancienTuteurNePossedePlusCadetApresChangement() {
    Operateur ancien = creerOperateur();

    Operateur nouveau = new Operateur(
        3, "Durand", "Luc", "0622222222",
        Genre.HOMME,
        java.util.Set.of(Competence.geologie)
    );

    Cadet cadet = creerCadet(ancien);

    cadet.changerTuteur(nouveau);

    assertFalse(ancien.getCadets().contains(cadet));
    assertTrue(nouveau.getCadets().contains(cadet));
}
}
