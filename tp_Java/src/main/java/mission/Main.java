package mission;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import engins.Drone;
import engins.Position;
import engins.Rover;
import monde.Carte;
import monde.CorpsCeleste;
import monde.TypeTerrain;
import monde.Zone;
import personne.Cadet;
import personne.Competence;
import personne.Directeur;
import personne.Genre;
import personne.Operateur;

public class Main {

    private static final long GRAINE = 42;
    private static final long TEMPS_PAR_ZONE_MS = 200;
    private static final double PROBA_EXPLORATION = 0.8;
    private static final double PROBA_PANNE = 0.1;
    private static final long DELAI_MAX_SECONDES = 10;

    public static void main(String[] args) {

        try (RapportRepository repository = new RapportRepository("astro");
                GestionnaireMission gestionnaire =
                    new GestionnaireMission(repository, GRAINE, TEMPS_PAR_ZONE_MS, PROBA_EXPLORATION, PROBA_PANNE)) {

            CorpsCeleste lune = creerCorps("Lune", false);
            CorpsCeleste mars = creerCorps("Mars", true);
            CorpsCeleste europe = creerCorps("Europe", false);
            CorpsCeleste titan = creerCorps("Titan", true);

            Directeur directeur = new Directeur(1, "Armstrong", "Lea", "0600000001", Genre.FEMME);

            Operateur opLune = new Operateur(2, "Durand", "Paul", "0600000002", Genre.HOMME,
                    EnumSet.of(Competence.Pilotage_de_rover));
            Operateur opMars = new Operateur(3, "Martin", "Julie", "0600000003", Genre.FEMME,
                    EnumSet.of(Competence.Pilotage_de_rover, Competence.Pilotage_de_drone));
            Operateur opEurope = new Operateur(4, "Petit", "Karim", "0600000004", Genre.HOMME,
                    EnumSet.of(Competence.Pilotage_de_rover, Competence.geologie));
            Operateur opTitan = new Operateur(5, "Moreau", "Sofia", "0600000005", Genre.FEMME,
                    EnumSet.of(Competence.Pilotage_de_rover, Competence.Pilotage_de_drone));
            Cadet cadet = new Cadet(6, "Leroy", "Tom", "0600000006", Genre.HOMME, opMars);

            gestionnaire.ajouterPersonne(directeur);
            gestionnaire.ajouterPersonne(opLune);
            gestionnaire.ajouterPersonne(opMars);
            gestionnaire.ajouterPersonne(opEurope);
            gestionnaire.ajouterPersonne(opTitan);
            gestionnaire.ajouterPersonne(cadet);

            Rover roverLune = new Rover(10, "Lunokhod", new Position(0, 0));
            Rover roverMars = new Rover(11, "Curiosity", new Position(0, 0));
            Drone droneMars = new Drone(12, "Ingenuity", new Position(0, 0));
            Rover roverEurope = new Rover(13, "Clipper-1", new Position(0, 0));
            Rover roverTitan = new Rover(14, "Dragonfly-R", new Position(0, 0));
            Drone droneTitan = new Drone(15, "Dragonfly-D", new Position(0, 0));

            Mission mLune = new Mission("Selene", lune, LocalDate.of(2027, 6, 15), 80_000_000L, directeur);
            mLune.ajouterOperateur(opLune);
            mLune.ajouterEngin(roverLune);
            ajouterZones(mLune, lune, 4);

            Mission mMars = new Mission("Ares", mars, LocalDate.of(2028, 3, 1), 250_000_000L, directeur);
            mMars.ajouterOperateur(opMars);
            mMars.ajouterEngin(roverMars);
            mMars.ajouterEngin(droneMars);
            ajouterZones(mMars, mars, 5);

            Mission mEurope = new Mission("Glace", europe, LocalDate.of(2029, 1, 10), 400_000_000L, directeur);
            mEurope.ajouterOperateur(opEurope);
            mEurope.ajouterEngin(roverEurope);
            ajouterZones(mEurope, europe, 4);

            Mission mTitan = new Mission("Dragon", titan, LocalDate.of(2030, 5, 20), 600_000_000L, directeur);
            mTitan.ajouterOperateur(opTitan);
            mTitan.ajouterEngin(roverTitan);
            mTitan.ajouterEngin(droneTitan);
            ajouterZones(mTitan, titan, 5);

            System.out.println("=== Test d'une mission invalide (drone sur la Lune) ===");
            Mission invalide = new Mission("Impossible", lune, LocalDate.of(2027, 1, 1), 1_000L, directeur);
            invalide.ajouterOperateur(opMars);
            invalide.ajouterEngin(droneMars);
            ajouterZones(invalide, lune, 1);
            try {
                invalide.verifierDemarrage();
            } catch (MissionException e) {
                System.out.println("Refusée : " + e.getMessage());
            }

            gestionnaire.planifier(mTitan);
            gestionnaire.planifier(mMars);
            gestionnaire.planifier(mEurope);
            gestionnaire.planifier(mLune);

            System.out.println();
            System.out.println("=== Missions planifiées (la plus proche d'abord) ===");
            for (Mission m : gestionnaire.listerPlanifiees()) {
                System.out.println(m.getLancement() + " - " + m.getNom() + " (" + m.getCorpsCeleste().getNom() + ")");
            }

            System.out.println();
            System.out.println("=== Lancement de 3 missions ===");
            List<Future<RapportMission>> futurs = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                futurs.add(gestionnaire.lancerProchaine());
            }
            System.out.println("Statut de " + mLune.getNom() + " : " + mLune.getStatut());
            System.out.println("Statut de " + mMars.getNom() + " : " + mMars.getStatut());
            System.out.println("Statut de " + mEurope.getNom() + " : " + mEurope.getStatut());

            System.out.println();
            System.out.println("=== Tentative de lancer une 4e mission ===");
            try {
                gestionnaire.lancerProchaine();
            } catch (MissionException e) {
                System.out.println("Refusé : " + e.getMessage());
            }

            System.out.println();
            System.out.println("=== Rapports ===");
            for (Future<RapportMission> futur : futurs) {
                afficherRapport(futur);
            }

            System.out.println();
            System.out.println("=== Lancement de la 4e mission ===");
            Future<RapportMission> dernier = gestionnaire.lancerProchaine();
            System.out.println("Terminée ? " + dernier.isDone() + " (statut : " + mTitan.getStatut() + ")");
            afficherRapport(dernier);

            System.out.println();
            System.out.println("=== Missions terminées (de la plus chère à la moins chère) ===");
            for (Mission m : gestionnaire.listerTerminees()) {
                System.out.println(m.getBudget() + " - " + m.getNom() + " : " + m.getStatut()
                        + " (taux d'exploration " + Math.round(m.tauxExploration() * 100) + " %)");
            }

            System.out.println();
            System.out.println("=== Tous les rapports en base ===");
            for (RapportMission r : repository.trouverTous()) {
                System.out.println("n°" + r.getId() + " - " + r.getNomMission() + " (" + r.getCorpsCeleste() + ") : "
                        + (r.isReussie() ? "réussite" : "échec"));
            }

            System.out.println();
            System.out.println("=== Rapports en base pour Mars ===");
            for (RapportMission r : repository.trouverParCorpsCeleste("Mars")) {
                System.out.println("n°" + r.getId() + " - " + r.getNomMission() + " : " + r.getNbZonesExplorees()
                        + " zones explorées");
            }

            System.out.println();
            System.out.println("Opérateurs disponibles : " + gestionnaire.operateursDisponibles().size());
            System.out.println("Opérateurs occupés : " + gestionnaire.operateursOccupes().size());
        }
        System.out.println();
        System.out.println("Pool fermé, programme terminé.");
    }

    private static CorpsCeleste creerCorps(String nom, boolean atmosphere) {
        final int taille = 5;
        List<Zone> zones = new ArrayList<>();

        for (int y = 0; y < taille; y++) {
            for (int x = 0; x < taille; x++) {
                zones.add(new Zone(x, y, TypeTerrain.values()[0], 1 + (x + y) % 10));
            }
        }

        return new CorpsCeleste(nom, atmosphere, new Carte(taille, taille, zones));
    }

    private static void ajouterZones(Mission mission, CorpsCeleste corps, int nb) {
        for (int x = 0; x < nb; x++) {
            mission.ajouterZoneObjectif(corps.getCarte().getZone(x, 0));
        }
    }

    private static void afficherRapport(Future<RapportMission> futur) {
        try {
            System.out.println(futur.get(DELAI_MAX_SECONDES, TimeUnit.SECONDS));
            System.out.println();
        } catch (TimeoutException e) {
            System.out.println("Mission pas terminée dans le délai de " + DELAI_MAX_SECONDES + " s");
        } catch (ExecutionException e) {
            System.out.println("La simulation a échoué : " + e.getCause());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Attente interrompue");
        }
    }
}