package monde;


import java.util.EnumSet;
import engins.Echantillon;
import java.util.Objects;
import java.util.Set;

public class Zone {
    private final int x;
    private final int y;
    private final TypeTerrain terrain;
    private final int interetScientifique;

    private final Set<TypeEngin> typesEnginsAyantExplore =
        EnumSet.noneOf(TypeEngin.class);

    private Echantillon echantillon;

    public Zone(int x, int y, TypeTerrain terrain, int interetScientifique) {
        if (x < 0 || y < 0) {
            throw new IllegalArgumentException(
                "Les coordonnées ne peuvent pas être négatives."
            );
        }

        this.x = x;
        this.y = y;
        this.terrain = Objects.requireNonNull(terrain);

        if (interetScientifique < 0 || interetScientifique > 10) {
            throw new IllegalArgumentException(
                "L'intérêt scientifique doit être compris entre 0 et 10."
            );
        }

        this.interetScientifique = interetScientifique;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public TypeTerrain getTerrain() {
        return terrain;
    }

    public int getInteretScientifique() {
        return interetScientifique;
    }

    public synchronized  Echantillon getEchantillon() {
        return echantillon;
    }

    public synchronized  boolean estExplorable(TypeEngin typeEngin) {
        Objects.requireNonNull(typeEngin);

        return !typesEnginsAyantExplore.contains(typeEngin);
    }

    public synchronized void enregistrerPrelevement(Echantillon echantillon) {
        Objects.requireNonNull(echantillon, "L'échantillon est obligatoire.");

        if (typesEnginsAyantExplore.contains(TypeEngin.ROVER)) {
            throw new IllegalStateException(
                "Cette zone a déjà été explorée par un rover."
            );
        }

        if (this.echantillon != null) {
            throw new IllegalStateException(
                "Un échantillon a déjà été enregistré pour cette zone."
            );
        }

        this.echantillon = echantillon;
        typesEnginsAyantExplore.add(TypeEngin.ROVER);
    }
    
    public synchronized void marquerExplore(TypeEngin typeEngin) {
        Objects.requireNonNull(typeEngin, "Le type d'engin est obligatoire.");

        if (!estExplorable(typeEngin)) {
            throw new IllegalStateException(
                "Cette zone a déjà été explorée par un engin de ce type."
            );
        }

        typesEnginsAyantExplore.add(typeEngin);
    }
    
    public synchronized boolean estCartographiee() {
        return typesEnginsAyantExplore.contains(TypeEngin.DRONE);
    }
    
    public synchronized  boolean estExploree() {
        return !typesEnginsAyantExplore.isEmpty();
    }
}