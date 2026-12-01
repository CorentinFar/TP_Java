package personne;
import mission.*;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class Directeur extends Personne {

	
	private long budget_tot;
	private final Set<Mission> missionsEnCours = new LinkedHashSet<Mission>();
	
	public Directeur(int id, String nom, String prenom, String tel, Genre g) {
		super(id,  nom,  prenom,  tel,  g);
		budget_tot = 0;
	}

	public long getBudget_tot() {
		return budget_tot;
	}
 
	@Override
	public String toString() {
		return "Directeur [budget_tot=" + budget_tot + ", " + super.toString() + "]";
	}
 
	@Override
	public String getRole() {
		return "Directeur";
	}
 
	public void ajouterMissionEnCours(Mission m) {
		if (!missionsEnCours.add(m)) {
			throw new IllegalStateException("Mission déjà dirigée : " + m.getNom());
		}
	}
 
	public boolean dirige(Mission m) {
		return missionsEnCours.contains(m);
	}
 
	/** Retire la mission des missions en cours ; si elle est réussie, son budget s'ajoute au total. */
	public void terminerMission(Mission m, boolean reussie) {
		if (missionsEnCours.remove(m) && reussie) {
			this.budget_tot += m.getBudget();
		}
	}
 
	public Set<Mission> getMissionEnCours() {
		return Collections.unmodifiableSet(this.missionsEnCours);
	}
}
 
