package monde;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Carte {
private final int largeur;
private final int hauteur;
private final List<Zone> zones;

public Carte(int largeur, int hauteur, List<Zone> zones) {
    if (largeur <= 0 || hauteur <= 0) {
        throw new IllegalArgumentException("La largeur et la hauteur doivent être positives.");
    }

    Objects.requireNonNull(zones, "La liste de zones est obligatoire.");

    if (zones.size() != largeur * hauteur) {
        throw new IllegalArgumentException("La liste doit contenir largeur × hauteur zones.");
    }

    this.largeur = largeur;
    this.hauteur = hauteur;
    this.zones = new ArrayList<>(zones); // ArrayList ?

    for (int index = 0; index < this.zones.size(); index++) {
        Zone zone = Objects.requireNonNull(this.zones.get(index),"Une zone ne peut pas être nulle.");

        int xAttendu = index % largeur;
        int yAttendu = index / largeur;

        if (zone.getX() != xAttendu || zone.getY() != yAttendu) {
            throw new IllegalArgumentException(
                "Les zones doivent être dans l'ordre des coordonnées."
            );
        }
    }
}

public int getLargeur() {
    return largeur;
}

public int getHauteur() {
    return hauteur;
}

public List<Zone> getZones() {
    return Collections.unmodifiableList(zones);
}

public Zone getZone(int x, int y) {
    if (x < 0 || x >= largeur || y < 0 || y >= hauteur) {
        throw new IndexOutOfBoundsException(
            "Les coordonnées sont en dehors de la carte."
        );
    }

    int index = y * largeur + x;
    return zones.get(index);
}



public double calculerTauxExploration() {
    long nombreZonesExplorees = zones.stream().filter(Zone::estExploree).count();

    return 100.0 * nombreZonesExplorees / zones.size();
}
}