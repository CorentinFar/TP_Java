package mission;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;

import engins.*;

/*
 * Simulation d'une mission, exécutée dans un thread du pool.
 * Pilotée par le temps et le hasard (Random injecté : graine fixe dans les tests).
 */
public class SimulationMission implements Callable<RapportMission> {

	private final Mission mission;
	private final Random random;
	private final long tempsParZoneMs;
	private final double probaExploration;
	private final double probaPanne;

	public SimulationMission(Mission mission, Random random, long tempsParZoneMs,
			double probaExploration, double probaPanne) {
		if (tempsParZoneMs < 0) {
			throw new IllegalArgumentException("Le temps par zone ne peut pas être négatif");
		}
		if (probaExploration < 0 || probaExploration > 1 || probaPanne < 0 || probaPanne > 1) {
			throw new IllegalArgumentException("Les probabilités doivent être comprises entre 0 et 1");
		}
		this.mission = mission;
		this.random = random;
		this.tempsParZoneMs = tempsParZoneMs;
		this.probaExploration = probaExploration;
		this.probaPanne = probaPanne;
	}

	/*
	 * 1. durée, 2. zones, 3. pannes, 4. fin de mission et rapport.
	 * Si le thread est interrompu (arrêt forcé du pool), l'InterruptedException
	 * remonte : la tâche s'arrête proprement.
	 */
	@Override
	public RapportMission call() throws InterruptedException {
		Thread.sleep(dureeSimulation());
		int nbEchantillons = explorerZones();
		tirerPannes();
		return mission.terminer(nbEchantillons);
	}

	/** (nombre de zones objectifs × temps par zone) / nombre d'engins. */
	private long dureeSimulation() {
		return mission.getZonesObjectifs().size() * tempsParZoneMs / mission.getEngins().size();
	}

	/** Chaque zone est explorée avec la probabilité donnée, par un engin tiré au sort. */
	private int explorerZones() {
		List<Engin> engins = new ArrayList<>(mission.getEngins());
		int nbEchantillons = 0;
		for (Zone zone : mission.getZonesObjectifs()) {
			if (random.nextDouble() < probaExploration) {
				Engin engin = engins.get(random.nextInt(engins.size()));
				nbEchantillons += engin.explorer(zone, random);
			}
		}
		return nbEchantillons;
	}

	private void tirerPannes() {
		for (Engin engin : mission.getEngins()) {
			if (random.nextDouble() < probaPanne) {
				engin.tomberEnPanne();
			}
		}
	}
}