package engins;

import monde.TypeEchantillon;
import java.util.Objects;

public class Echantillon {
    private final TypeEchantillon type;
    private final double masse;

    public Echantillon(TypeEchantillon type, double masse) {
        this.type = Objects.requireNonNull(type, "Le type est obligatoire.");

        if (masse <= 0 || Double.isNaN(masse) || Double.isInfinite(masse)) {
            throw new IllegalArgumentException("La masse doit être positive.");
        }

        this.masse = masse;
    }

    public TypeEchantillon getType() {
        return type;
    }

    public double getMasse() {
        return masse;
    }

    @Override
    public String toString() {
        return type + " (" + masse + " g)";
    }
}

