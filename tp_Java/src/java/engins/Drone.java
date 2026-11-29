package engins;


import java.util.Objects;
import monde.TypeEngin;
import monde.Zone;
import monde.CorpsCeleste;

public class Drone extends Engin
        implements Deplacement, CapaciteCartographie {

    public Drone(long id, String nom, Position position) {
        super(id, nom, position);
    }

    @Override
    public void seDeplacer(Position position) {
        mettreAJourPosition(position);
    }


    public boolean peutVolerSur(CorpsCeleste corps) {
        Objects.requireNonNull(
            corps,"Le corps céleste est obligatoire.");

        return corps.possedeAtmosphere();
    }


    @Override
    public void cartographier(Zone zone) {

        if (getEtat() != EtatEngin.EN_MISSION) {
            throw new IllegalStateException(
                "Le drone doit être en mission pour cartographier.");
        }

        Objects.requireNonNull(
            zone,
            "La zone est obligatoire."
        );

        if (!zone.estExplorable(TypeEngin.DRONE)) {
            throw new IllegalStateException("Cette zone a déjà été cartographiée par un drone."
            );
        }

        zone.marquerExplore(TypeEngin.DRONE);
    }
}
