package engins;

import java.util.Objects;
import java.util.Random;

import monde.*;
import personne.*;

public class Rover extends Engin implements Deplacement, CapacitePrelevement {

    private final Random rand;

    public Rover(long id, String nom, Position position) {
        this(id, nom, position, new Random());
    }

    public Rover(long id, String nom, Position position, Random rand) {
        super(id, nom, position);
        this.rand = Objects.requireNonNull(rand, "Le générateur aléatoire est obligatoire.");
    }

    @Override
    public TypeEngin getType() {
        return TypeEngin.ROVER;
    }

    @Override
    public Competence getCompetenceRequise() {
        return Competence.Pilotage_de_rover;
    }

    @Override
    public boolean peutOperer(CorpsCeleste corps) {
        return true;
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

        TypeEchantillon[] types = TypeEchantillon.values();
        TypeEchantillon type = types[rand.nextInt(types.length)];

        double masse = 0.1 + rand.nextDouble() * 9.9;

        Echantillon resultat = new Echantillon(type, masse);

        zone.enregistrerPrelevement(resultat);

        return resultat;
    }
}