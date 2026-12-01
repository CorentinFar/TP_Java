
package personne;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class OperateurTest {

    private Operateur creerOperateur() {
        return new Operateur(
            1,
            "Dupont",
            "Jean",
            "0600000000",
            Genre.HOMME,
            Set.of(Competence.Pilotage_de_rover,
                   Competence.geologie)
        );
    }

    @Test
    void creationOperateurValide() {
        Operateur operateur = creerOperateur();

        assertEquals(1, operateur.getId());
        assertEquals("Dupont", operateur.getNom());
        assertEquals("Jean", operateur.getPrenom());
        assertEquals("0600000000", operateur.getTel());
        assertEquals(Genre.HOMME, operateur.getGenre());
    }

    @Test
    void roleOperateurCorrect() {
        Operateur operateur = creerOperateur();

        assertEquals("Operateur", operateur.getRole());
    }

    @Test
    void creationAvecCompetencesValides() {
        Operateur operateur = creerOperateur();

        assertEquals(2, operateur.getCompetences().size());
        assertTrue(operateur.aCompetence(Competence.geologie));
        assertTrue(operateur.aCompetence(Competence.Pilotage_de_rover));
    }

    @Test
    void creationSansCompetenceRefusee() {
        assertThrows(IllegalArgumentException.class, () ->
            new Operateur(1, "Dupont", "Jean", "0600000000",
                Genre.HOMME, Set.of())
        );
    }

    @Test
    void creationAvecPlusDeTroisCompetencesRefusee() {
        Set<Competence> competences = Set.of(
            Competence.Pilotage_de_rover,
            Competence.Pilotage_de_drone,
            Competence.geologie,
            Competence.energie
        );

        assertThrows(IllegalArgumentException.class, () ->
            new Operateur(1, "Dupont", "Jean", "0600000000",
                Genre.HOMME, competences)
        );
    }

    @Test
    void creationAvecCompetencesNullesRefusee() {
        assertThrows(IllegalArgumentException.class, () ->
            new Operateur(1, "Dupont", "Jean", "0600000000",
                Genre.HOMME, null)
        );
    }

    @Test
    void modificationCompetencesValide() {
        Operateur operateur = creerOperateur();

        Set<Competence> nouvellesCompetences =
            Set.of(Competence.Pilotage_de_drone);

        operateur.setCompetences(nouvellesCompetences);

        assertEquals(nouvellesCompetences, operateur.getCompetences());
    }

    @Test
    void modificationAvecCompetencesInvalidesRefusee() {
        Operateur operateur = creerOperateur();

        assertThrows(IllegalArgumentException.class, () ->
            operateur.setCompetences(Set.of())
        );

        // Les anciennes compétences doivent être conservées.
        assertEquals(2, operateur.getCompetences().size());
    }

    @Test
    void competencesRetourneesNonModifiables() {
        Operateur operateur = creerOperateur();

        assertThrows(UnsupportedOperationException.class, () ->
            operateur.getCompetences().add(Competence.energie)
        );
    }

    @Test
    void competencesInitialesCopiees() {
        Set<Competence> competences = new HashSet<>();
        competences.add(Competence.geologie);

        Operateur operateur = new Operateur(
            1, "Dupont", "Jean", "0600000000",
            Genre.HOMME, competences
        );

        // On modifie le Set d'origine.
        competences.add(Competence.energie);

        // L'opérateur ne doit pas être affecté.
        assertEquals(1, operateur.getCompetences().size());
    }
}
