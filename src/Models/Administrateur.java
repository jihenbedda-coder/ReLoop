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
		moderer(a, StatutAnnonce.REFUSEE);
	}
	//accepter annonce
	public void accepterAnnonce(Annonce a) {
		moderer(a, StatutAnnonce.ACTIVE);
	}
	// seule une annonce en attente peut être modérée
	private void moderer(Annonce a, StatutAnnonce decision) {
		if (a.consulterStatut() != StatutAnnonce.EN_ATTENTE) {
			System.out.println("Cette annonce n'est pas en attente.");
			return;
		}
		a.setStatut(decision);
		a.setModerateur(this);
		System.out.println("Annonce " + decision);
	}
	// liste en mémoire (remplacée plus tard par la base de données)
	private final ArrayList<Utilisateur> utilisateurs = new ArrayList<>();

	public void ajouterUtilisateur(Utilisateur u) {
		if (u != null && !utilisateurs.contains(u)) {
			utilisateurs.add(u);
		}
	}
	//consulterUtilisateurs
	public ArrayList<Utilisateur> consulterUtilisateurs() {
		return new ArrayList<>(utilisateurs);
	}
	
}
