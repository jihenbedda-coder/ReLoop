package Models;

import java.util.ArrayList;

public class Administrateur  extends Utilisateur{

	public Administrateur(int idUtilisateur, String nom, String prenom, String email, String motDePasse,
			String telephone, Adresse adresse) throws Exception {
		super(idUtilisateur, nom, prenom, email, motDePasse, telephone, adresse);
		
	}
	//bloquer
	public void bloquerUtilisateur(Utilisateur u) {
		
	  u.bloquer();
	  System.out.println("Bloquage effectué avec succes");
	}
	//debloquer
	
	public  void debloquerUtilisateur(Utilisateur u) {
		u.debloquer();
		System.out.println("Debloquage effectué avec succes ");
		
	}
	//refuser annonce
	public void refuserAnnonce(Annonce a) {
		System.out.println("Annonce refusée !!");
		a.setStatut("REFUSEE");
		
	}
	//accepter annonce
	public void accepterAnnonce(Annonce a) {
		System.out.println("Annonce Acceptee !!");
		a.setStatut("ACCEPTEE");
	}
	//consulterUtilisateurs
	public ArrayList<Utilisateur> consulterUtilisateur(){
		System.out.println("Liste des utilisateurs :");

        return new ArrayList<Utilisateur>(); 
		
	}

	
}
