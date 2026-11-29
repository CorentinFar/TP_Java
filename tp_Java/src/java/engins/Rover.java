package engins;

import java.util.Objects;
import java.util.Random;
import monde.TypeEngin;
import monde.TypeEchantillon;
import monde.Zone;

public class Rover extends Engin implements Deplacement, CapacitePrelevement {

    private final Random Rand = new Random();

    public Rover(long id, String nom, Position position) {
        super(id, nom, position);
    }

    @Override
    public void seDeplacer(Position position) {
        mettreAJourPosition(position);
    }

    @Override
    public Echantillon prelever(Zone zone) {
        if (getEtat() != EtatEngin.EN_MISSION) {
            throw new IllegalStateException(
                "Le rover doit être en mission pour prélever."
            );
        }

        Objects.requireNonNull(zone, "La zone est obligatoire.");

        if (!zone.estExplorable(TypeEngin.ROVER)) {
            throw new IllegalStateException(
                "Cette zone a déjà été explorée par un rover."
            );
        }

        TypeEchantillon[] types = TypeEchantillon.values();
        TypeEchantillon type = types[Rand.nextInt(types.length)];

        // Masse aléatoire entre 0,1 et 10 grammes.
        double masse = 0.1 + Rand.nextDouble() * 9.9;

        Echantillon resultat = new Echantillon(type, masse);

        zone.marquerExplore(TypeEngin.ROVER);
        zone.enregistrerEchantillon(resultat);

 	return resultat; */
    }
} 
