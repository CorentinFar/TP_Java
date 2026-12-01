package engins;

import java.util.Objects;

import monde.*;
import personne.*;

public class Drone extends Engin implements Deplacement, CapaciteCartographie {

    public Drone(long id, String nom, Position position) {
        super(id, nom, position);
    }

    @Override
    public TypeEngin getType() {
        return TypeEngin.DRONE;
    }

    @Override
    public Competence getCompetenceRequise() {
        return Competence.Pilotage_de_drone;
    }

    @Override
    public boolean peutOperer(CorpsCeleste corps) {
        return peutVolerSur(corps);
    }

    @Override
    public void seDeplacer(Position position) {
        mettreAJourPosition(position);
    }

    public boolean peutVolerSur(CorpsCeleste corps) {
        Objects.requireNonNull(corps, "Le corps céleste est obligatoire.");
        return corps.possedeAtmosphere();
    }

    @Override
    public void cartographier(Zone zone) {
        if (getEtat() != EtatEngin.EN_MISSION) {
            throw new IllegalStateException(
                "Le drone doit être en mission pour cartographier."
            );
        }

        Objects.requireNonNull(zone, "La zone est obligatoire.");

        zone.marquerExplore(TypeEngin.DRONE);
    }
}