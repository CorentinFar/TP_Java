package personne;
import mission.*;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Operateur extends Personne{

	private static final int MIN_COMPETENCES = 1;
    private static final int MAX_COMPETENCES = 3;
	
	private EnumSet<Competence> competences ; 
	private Set<Cadet> cadets = new HashSet<Cadet>();
	private Mission missionCourante;
	
	public Operateur(int id, String nom, String prenom, String tel, Genre g, Set<Competence> c) {
		super(id, nom, prenom, tel, g);
		this.competences = copieValidee(c);
	}
 
	private static EnumSet<Competence> copieValidee(Set<Competence> c) {
		if (c == null) {
			throw new IllegalArgumentException("Les compétences ne peuvent pas être nulles");
		}
		EnumSet<Competence> copie = EnumSet.noneOf(Competence.class);
		copie.addAll(c);
		if (copie.size() < MIN_COMPETENCES || copie.size() > MAX_COMPETENCES) {
			throw new IllegalArgumentException("Un opérateur a entre " + MIN_COMPETENCES + " et " + MAX_COMPETENCES
					+ " compétences (reçu : " + copie.size() + ")");
		}
		return copie;
	}
 
	public Set<Competence> getCompetences() {
		return Collections.unmodifiableSet(competences);
	}
 
	public void setCompetences(Set<Competence> c) {
		this.competences = copieValidee(c);
	}
 
	public Set<Cadet> getCadets() {
		return Collections.unmodifiableSet(cadets);
	}
 
	public Mission getMissionCourante() {
		return this.missionCourante;
	}
 
	@Override
	public String getRole() {
		return "Operateur";
	}
 
	@Override
	public String toString() {
		return "Operateur [competences=" + competences + ", nbCadets=" + cadets.size()
				+ ", mission=" + (missionCourante == null ? "aucune" : missionCourante.getNom())
				+ ", " + super.toString() + "]";
	}
 
	public boolean aCompetence(Competence c) {
		return this.competences.contains(c);
	}
 
	public boolean estDisponible() {
		return this.missionCourante == null;
	}
 
	public void affecterA(Mission m) {
		Objects.requireNonNull(m, "La mission est obligatoire");
		if (this.missionCourante != null) {
			throw new IllegalStateException("L'opérateur est déjà affecté à la mission : " + this.missionCourante.getNom());
		}
		this.missionCourante = m;
	}
 
	public void liberer() {
		this.missionCourante = null;
	}
 
	void ajouterCadet(Cadet c) {
		cadets.add(c);
	}
 
	void retirerCadet(Cadet c) {
		cadets.remove(c);
	}
 
	
	public Operateur getPromotion(Cadet c) {
		if (!cadets.contains(c)) {
			throw new IllegalStateException("L'opérateur n'est pas le tuteur de ce Cadet");
		}
		if (!c.estPromouvable()) {
			throw new IllegalStateException("Le Cadet n'a pas validé 3 missions réussies");
		}
		Operateur nouveau = new Operateur(c.getId(), c.getNom(), c.getPrenom(), c.getTel(), c.getGenre(), this.competences);
		cadets.remove(c);
		return nouveau;
	}
}
