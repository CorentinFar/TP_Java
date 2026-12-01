package personne;
import mission.*;

import java.util.Objects;

public class Cadet extends Personne{

	private static final int MISSIONS_POUR_PROMOTION = 3;
	 
	private Operateur tuteur;
	private int nb_reussi;
 
	public Cadet(int id, String nom, String prenom, String tel, Genre g, Operateur t) {
		super(id, nom, prenom, tel, g);
		this.tuteur = Objects.requireNonNull(t, "Le cadet a besoin d'un operateur pour le guider");
		this.nb_reussi = 0;
		t.ajouterCadet(this); 
	}
	
	public Operateur getTuteur() {
		return tuteur;
	}

	public void setTuteur(Operateur tuteur) {
		this.tuteur = tuteur;
	}

	public int getNb_reussi() {
		return nb_reussi;
	}

	public void setNb_reussi(int nb_reussi) {
		this.nb_reussi = nb_reussi;
	}

	@Override
	public String toString() {
		return "Cadet [tuteur=" + tuteur.getNom() + ", nb_reussi=" + nb_reussi + ", " + super.toString() + "]";
	}
 
	@Override
	public String getRole() {
		return "Cadet";
	}
	

	public void changerTuteur(Operateur nouveau) {
		Objects.requireNonNull(nouveau, "Le cadet a besoin d'un operateur pour le guider");
		this.tuteur.retirerCadet(this);
		this.tuteur = nouveau;
		nouveau.ajouterCadet(this);
	}
 
	/** Le cadet n'a pas de mission propre : c'est celle de son tuteur. */
	public Mission getMissionCourante() {
		return this.tuteur.getMissionCourante();
	}
 
	public boolean estDisponible() {
		return this.tuteur.estDisponible();
	}
 
	public void enregistrerMission(boolean reussie) {
		if (reussie) {
			this.nb_reussi++;
		}
	}
 
	public boolean estPromouvable() {
		return this.nb_reussi >= MISSIONS_POUR_PROMOTION;
	}
}