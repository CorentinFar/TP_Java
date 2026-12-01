package mission;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Callable;


import engins.*;
import monde.*;

public class SimulationMission implements Callable<RapportMission> {

    private final Mission mission;
    private final Random random;
    private final long tempsParZoneMs;
    private final double probaExploration;
    private final double probaPanne;

    public SimulationMission(Mission mission, Random random, long tempsParZoneMs,
            double probaExploration, double probaPanne) {
        if (tempsParZoneMs < 0) {
            throw new IllegalArgumentException(
                "Le temps par zone ne peut pas être négatif."
            );
        }

        if (probaExploration < 0 || probaExploration > 1 || probaPanne < 0 || probaPanne > 1) {
            throw new IllegalArgumentException(
                "Les probabilités doivent être comprises entre 0 et 1."
            );
        }

        this.mission = Objects.requireNonNull(mission, "La mission est obligatoire.");
        this.random = Objects.requireNonNull(random, "Le générateur aléatoire est obligatoire.");
        this.tempsParZoneMs = tempsParZoneMs;
        this.probaExploration = probaExploration;
        this.probaPanne = probaPanne;
    }

    @Override
    public RapportMission call() throws InterruptedException {
        Thread.sleep(dureeSimulation());

        int nbEchantillons = explorerZones();

        return mission.terminer(nbEchantillons, tirerPannes());
    }

    private long dureeSimulation() {
        return mission.getZonesObjectifs().size() * tempsParZoneMs / mission.getEngins().size();
    }

    private int explorerZones() {
        List<Engin> engins = new ArrayList<>(mission.getEngins());
        int nbEchantillons = 0;

        for (Zone zone : mission.getZonesObjectifs()) {
            if (random.nextDouble() < probaExploration) {
                Engin engin = engins.get(random.nextInt(engins.size()));

                nbEchantillons += explorer(engin, zone);
            }
        }

        return nbEchantillons;
    }

    private int explorer(Engin engin, Zone zone) {
        if (!zone.estExplorable(engin.getType())) {
            return 0;
        }

        if (engin instanceof CapacitePrelevement) {
            ((CapacitePrelevement) engin).prelever(zone);

            return 1;
        }

        if (engin instanceof CapaciteCartographie) {
            ((CapaciteCartographie) engin).cartographier(zone);
        }

        return 0;
    }

    private Set<Engin> tirerPannes() {
        Set<Engin> enPanne = new HashSet<>();

        for (Engin engin : mission.getEngins()) {
            if (random.nextDouble() < probaPanne) {
                enPanne.add(engin);
            }
        }

        return enPanne;
    }
}