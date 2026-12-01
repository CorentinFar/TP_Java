package mission;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import engins.Engin;
import engins.EtatEngin;
import monde.CorpsCeleste;
import monde.Zone;
import personne.Competence;
import personne.Directeur;
import personne.Operateur;
import personne.Personne;

public class Mission implements Comparable<Mission> {

    private static final int SEUIL_REUSSITE_POURCENT = 70;

    private static final Comparator<Mission> ORDRE_NATUREL =
        Comparator.comparing(Mission::getLancement).thenComparing(Mission::getNom);

    private final String nom;
    private final CorpsCeleste corpsCeleste;
    private final LocalDate lancement;
    private final long budget;
    private final Directeur directeur;

    private final Set<Operateur> operateurs = new LinkedHashSet<>();
    private final Set<Engin> engins = new LinkedHashSet<>();
    private final Set<Zone> zonesObjectifs = new LinkedHashSet<>();

    private volatile Statut statut = Statut.PLANIFIEE;

    public Mission(String nom, CorpsCeleste corpsCeleste, LocalDate lancement, long budget, Directeur directeur) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException(
                "Le nom de la mission est obligatoire."
            );
        }

        if (budget < 0) {
            throw new IllegalArgumentException(
                "Le budget ne peut pas être négatif."
            );
        }

        this.nom = nom;
        this.corpsCeleste = Objects.requireNonNull(corpsCeleste, "Le corps céleste est obligatoire.");
        this.lancement = Objects.requireNonNull(lancement, "La date de lancement est obligatoire.");
        this.budget = budget;
        this.directeur = Objects.requireNonNull(directeur, "Une mission a besoin d'un directeur.");
    }

    public String getNom() {
        return nom;
    }

    public CorpsCeleste getCorpsCeleste() {
        return corpsCeleste;
    }

    public LocalDate getLancement() {
        return lancement;
    }

    public long getBudget() {
        return budget;
    }

    public Statut getStatut() {
        return statut;
    }

    public Directeur getDirecteur() {
        return directeur;
    }

    public Set<Operateur> getOperateurs() {
        return Collections.unmodifiableSet(operateurs);
    }

    public Set<Engin> getEngins() {
        return Collections.unmodifiableSet(engins);
    }

    public Set<Zone> getZonesObjectifs() {
        return Collections.unmodifiableSet(zonesObjectifs);
    }

    public void ajouterOperateur(Operateur operateur) {
        verifierPlanifiee();

        operateurs.add(Objects.requireNonNull(operateur, "L'opérateur est obligatoire."));
    }

    public void ajouterEngin(Engin engin) {
        verifierPlanifiee();

        engins.add(Objects.requireNonNull(engin, "L'engin est obligatoire."));
    }

    public void ajouterZoneObjectif(Zone zone) {
        verifierPlanifiee();

        zonesObjectifs.add(Objects.requireNonNull(zone, "La zone est obligatoire."));
    }

    private void verifierPlanifiee() {
        if (statut != Statut.PLANIFIEE) {
            throw new MissionException(
                "La mission " + nom + " n'est plus planifiée : modification impossible."
            );
        }
    }

    public void verifierDemarrage() {
        verifierPlanifiee();

        if (engins.isEmpty()) {
            throw new MissionException(
                "La mission " + nom + " n'a aucun engin."
            );
        }

        if (zonesObjectifs.isEmpty()) {
            throw new MissionException(
                "La mission " + nom + " n'a aucune zone objectif."
            );
        }

        for (Engin engin : engins) {

            if (engin.getEtat() != EtatEngin.DISPONIBLE) {
                throw new MissionException(
                    "L'engin " + engin.getNom() + " n'est pas disponible (état : " + engin.getEtat() + ")."
                );
            }

            if (!engin.peutOperer(corpsCeleste)) {
                throw new MissionException(
                    "L'engin " + engin.getNom() + " ne peut pas opérer sur " + corpsCeleste.getNom() + "."
                );
            }

            if (!aOperateurCompetent(engin.getCompetenceRequise())) {
                throw new MissionException(
                    "Aucun opérateur compétent (" + engin.getCompetenceRequise()
                    + ") pour l'engin " + engin.getNom() + "."
                );
            }
        }

        for (Operateur operateur : operateurs) {
            if (!operateur.estDisponible()) {
                throw new MissionException(
                    "L'opérateur " + operateur.getNom() + " est déjà engagé sur une mission."
                );
            }
        }
    }

    private boolean aOperateurCompetent(Competence competence) {
        for (Operateur operateur : operateurs) {
            if (operateur.aCompetence(competence)) {
                return true;
            }
        }

        return false;
    }

    public void demarrer() {
        verifierDemarrage();

        statut = Statut.EN_COURS;
        directeur.ajouterMissionEnCours(this);

        for (Operateur operateur : operateurs) {
            operateur.affecterA(this);
        }

        for (Engin engin : engins) {
            engin.affecter();
        }
    }

    public Set<Personne> getParticipants() {
        Set<Personne> participants = new LinkedHashSet<>();

        participants.add(directeur);
        participants.addAll(operateurs);

        for (Operateur operateur : operateurs) {
            participants.addAll(operateur.getCadets());
        }

        return participants;
    }

    public RapportMission terminer(int nbEchantillons, Set<Engin> enginsEnPanne) {
        if (statut != Statut.EN_COURS) {
            throw new MissionException(
                "La mission " + nom + " n'est pas en cours."
            );
        }

        Objects.requireNonNull(enginsEnPanne, "La liste des engins en panne est obligatoire.");

        int explorees = nbZonesExplorees();
        int interet = interetTotal();
        boolean reussie = estReussie();

        statut = Statut.TERMINEE;

        for (Operateur operateur : operateurs) {
            operateur.liberer();
        }

        for (Engin engin : engins) {
            engin.terminerMission(enginsEnPanne.contains(engin));
        }

        return new RapportMission(nom, lancement, corpsCeleste.getNom(), explorees,
            nbEchantillons, interet, reussie, budget);
    }

    private int nbZonesExplorees() {
        int total = 0;

        for (Zone zone : zonesObjectifs) {
            if (zone.estExploree()) {
                total++;
            }
        }

        return total;
    }

    private int interetTotal() {
        int total = 0;

        for (Zone zone : zonesObjectifs) {
            if (zone.estExploree()) {
                total += zone.getInteretScientifique();
            }
        }

        return total;
    }

    public double tauxExploration() {
        if (zonesObjectifs.isEmpty()) {
            return 0.0;
        }

        return (double) nbZonesExplorees() / zonesObjectifs.size();
    }

    public boolean estReussie() {
        return !zonesObjectifs.isEmpty()
            && nbZonesExplorees() * 100 >= SEUIL_REUSSITE_POURCENT * zonesObjectifs.size();
    }

    @Override
    public int compareTo(Mission autre) {
        return ORDRE_NATUREL.compare(this, autre);
    }

    public static Comparator<Mission> parBudgetDecroissant() {
        return Comparator.comparingLong(Mission::getBudget).reversed().thenComparing(ORDRE_NATUREL);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof Mission)) {
            return false;
        }

        Mission autre = (Mission) o;

        return nom.equals(autre.nom) && lancement.equals(autre.lancement);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nom, lancement);
    }
}