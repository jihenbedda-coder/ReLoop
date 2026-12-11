package Models;

import java.util.ArrayList;

public class Administrateur  extends Utilisateur{

	public Administrateur(int idUtilisateur, String nom, String prenom, String email, String motDePasse,
			String telephone, Adresse adresse) throws Exception {
		super(idUtilisateur, nom, prenom, email, motDePasse, telephone, adresse);
		
	}
	 // CHARGEMENT depuis la base
    public Administrateur(int idUtilisateur, String nom, String prenom, String email,
                          String motDePasseHash, String telephone, Adresse adresse,
                          boolean compteBloque) {
        super(idUtilisateur, nom, prenom, email, motDePasseHash, telephone, adresse, compteBloque);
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
		a.setStatut(StatutAnnonce.REFUSEE);
		
	}
	//accepter annonce
	public void accepterAnnonce(Annonce a) {
		System.out.println("Annonce Acceptee !!");
		a.setStatut(StatutAnnonce.ACTIVE);
	}
	//consulterUtilisateurs
	public ArrayList<Utilisateur> consulterUtilisateur(){
		System.out.println("Liste des utilisateurs :");

        return new ArrayList<Utilisateur>(); 
		
	}

	
}
