package monde;

import java.util.Objects;

public class CorpsCeleste {
    private final String nom;
    private final boolean atmosphere;
    private final Carte carte;

    public CorpsCeleste(String nom, boolean atmosphere, Carte carte) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException(
                "Le nom du corps céleste est obligatoire."
            );
        }

        this.nom = nom;
        this.atmosphere = atmosphere;
        this.carte = Objects.requireNonNull(carte, "La carte est obligatoire.");
    }

    public String getNom() {
        return nom;
    }

    public boolean possedeAtmosphere() {
        return atmosphere;
    }

    public Carte getCarte() {
        return carte;
    }

    public double calculerTauxExploration() {
        return carte.calculerTauxExploration();
    }
}
