package mission;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import personne.Cadet;
import personne.Operateur;
import personne.Personne;

public class GestionnaireMission implements AutoCloseable {

    private static final int MAX_MISSIONS_EN_COURS = 3;
    private static final long DELAI_ARRET_SECONDES = 30;

    private final TreeSet<Mission> planifiees = new TreeSet<>();
    private final Set<Mission> enCours = new HashSet<>();
    private final List<Mission> terminees = new ArrayList<>();
    private final List<Personne> personnes = new ArrayList<>();

    private final ExecutorService executor = Executors.newFixedThreadPool(MAX_MISSIONS_EN_COURS);

    private final RapportRepository repository;

    private final long graine;
    private final long tempsParZoneMs;
    private final double probaExploration;
    private final double probaPanne;

    public GestionnaireMission(RapportRepository repository, long graine, long tempsParZoneMs,
            double probaExploration, double probaPanne) {
        this.repository = Objects.requireNonNull(repository, "Le dépôt de rapports est obligatoire.");
        this.graine = graine;
        this.tempsParZoneMs = tempsParZoneMs;
        this.probaExploration = probaExploration;
        this.probaPanne = probaPanne;
    }

    public synchronized void ajouterPersonne(Personne personne) {
        Objects.requireNonNull(personne, "La personne est obligatoire.");

        if (!personnes.contains(personne)) {
            personnes.add(personne);
        }
    }

    public synchronized void planifier(Mission mission) {
        Objects.requireNonNull(mission, "La mission est obligatoire.");

        if (mission.getStatut() != Statut.PLANIFIEE) {
            throw new MissionException(
                "Seule une mission planifiée peut être ajoutée : " + mission.getNom() + "."
            );
        }

        if (!planifiees.add(mission)) {
            throw new MissionException(
                "Mission déjà planifiée : " + mission.getNom() + "."
            );
        }
    }

    public synchronized Future<RapportMission> lancerProchaine() {
        if (executor.isShutdown()) {
            throw new MissionException(
                "Le gestionnaire est fermé."
            );
        }

        if (planifiees.isEmpty()) {
            throw new MissionException(
                "Aucune mission planifiée."
            );
        }

        if (enCours.size() >= MAX_MISSIONS_EN_COURS) {
            throw new MissionException(
                "Déjà " + MAX_MISSIONS_EN_COURS + " missions en cours."
            );
        }

        Mission mission = planifiees.first();

        mission.demarrer();

        planifiees.pollFirst();
        enCours.add(mission);

        Random random = new Random(graine + mission.hashCode());
        SimulationMission simulation = new SimulationMission(
            mission, random, tempsParZoneMs, probaExploration, probaPanne
        );

        Callable<RapportMission> tache = () -> {
            RapportMission rapport = simulation.call();

            try {
                repository.sauvegarder(rapport);
            } finally {
                cloturer(mission, rapport);
            }

            return rapport;
        };

        return executor.submit(tache);
    }

    private synchronized void cloturer(Mission mission, RapportMission rapport) {
        enCours.remove(mission);
        terminees.add(mission);

        boolean reussie = rapport.isReussie();

        mission.getDirecteur().terminerMission(mission, reussie);

        for (Operateur operateur : mission.getOperateurs()) {

            for (Cadet cadet : new ArrayList<>(operateur.getCadets())) {
                cadet.enregistrerMission(reussie);

                if (cadet.estPromouvable()) {
                    promouvoir(cadet);
                }
            }
        }

    }

    private void promouvoir(Cadet cadet) {
        Operateur nouveau = cadet.getTuteur().getPromotion(cadet);

        personnes.replaceAll(p -> p == cadet ? nouveau : p);

        if (!personnes.contains(nouveau)) {
            personnes.add(nouveau);
        }
    }

    public synchronized List<Mission> listerPlanifiees() {
        return new ArrayList<>(planifiees);
    }

    public synchronized List<Mission> listerTerminees() {
        List<Mission> copie = new ArrayList<>(terminees);

        copie.sort(Mission.parBudgetDecroissant());

        return copie;
    }

    public synchronized List<Operateur> operateursDisponibles() {
        return personnes.stream()
            .filter(Operateur.class::isInstance)
            .map(Operateur.class::cast)
            .filter(Operateur::estDisponible)
            .collect(Collectors.toList());
    }

    public synchronized List<Operateur> operateursOccupes() {
        return personnes.stream()
            .filter(Operateur.class::isInstance)
            .map(Operateur.class::cast)
            .filter(o -> !o.estDisponible())
            .collect(Collectors.toList());
    }

    public void fermer() {
        executor.shutdown();

        try {
            if (!executor.awaitTermination(DELAI_ARRET_SECONDES, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void close() {
        fermer();
    }
}