package mission;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

//entity pour classe persitante, sauvegardé
@Entity
public class RapportMission {

    @Id
    @GeneratedValue
    private Long id;

    private String nomMission;

    @Column(name = "date_mission")
    private LocalDate date;

    private String corpsCeleste;
    private int nbZonesExplorees;
    private int nbEchantillons;
    private int interetTotal;
    private boolean reussie;
    private long budget;

    protected RapportMission() {
    }

    public RapportMission(String nomMission, LocalDate date, String corpsCeleste,
            int nbZonesExplorees, int nbEchantillons, int interetTotal,
            boolean reussie, long budget) {
        this.nomMission = nomMission;
        this.date = date;
        this.corpsCeleste = corpsCeleste;
        this.nbZonesExplorees = nbZonesExplorees;
        this.nbEchantillons = nbEchantillons;
        this.interetTotal = interetTotal;
        this.reussie = reussie;
        this.budget = budget;
    }

    public Long getId() {
        return id;
    }

    public String getNomMission() {
        return nomMission;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getCorpsCeleste() {
        return corpsCeleste;
    }

    public int getNbZonesExplorees() {
        return nbZonesExplorees;
    }

    public int getNbEchantillons() {
        return nbEchantillons;
    }

    public int getInteretTotal() {
        return interetTotal;
    }

    public boolean isReussie() {
        return reussie;
    }

    public long getBudget() {
        return budget;
    }

    @Override
    public String toString() {
        String nl = System.lineSeparator();

        return "=== Rapport de la mission " + nomMission + " (n°" + id + ") ===" + nl
            + "Date de lancement : " + date + nl
            + "Corps céleste : " + corpsCeleste + nl
            + "Zones explorées : " + nbZonesExplorees + nl
            + "Échantillons rapportés : " + nbEchantillons + nl
            + "Intérêt scientifique total : " + interetTotal + nl
            + "Résultat : " + (reussie ? "RÉUSSITE" : "ÉCHEC") + nl
            + "Budget : " + budget;
    }
}