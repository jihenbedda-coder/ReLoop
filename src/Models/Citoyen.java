package Models;

import java.util.ArrayList;

public class Citoyen extends Utilisateur  {
	private  int ecoPoints ;
	private ArrayList<Annonce> mesAnnonces;
    private ArrayList<Demande> mesDemandes;

	public Citoyen(int idUtilisateur, String nom, String prenom, String email, String motDePasse, String telephone,
			Adresse adresse) throws Exception {
		super(idUtilisateur, nom, prenom, email, motDePasse, telephone, adresse);
		 this.ecoPoints=0;
		 this.mesAnnonces = new ArrayList<>();
		 this.mesDemandes = new ArrayList<>();
		 
	}
	  // CHARGEMENT depuis la base
    public Citoyen(int idUtilisateur, String nom, String prenom, String email,
                   String motDePasseHash, String telephone, Adresse adresse,
                   boolean compteBloque, int ecoPoints) {
        super(idUtilisateur, nom, prenom, email, motDePasseHash, telephone, adresse, compteBloque);
        this.ecoPoints = ecoPoints;
    }
    
	
	public int getEcoPoints() {
		return ecoPoints;
	}
	public void setEcoPoints(int ecoPoints) {
		this.ecoPoints = ecoPoints;
	}
	public void publierAnnonce(Annonce a) {
		mesAnnonces.add(a);
		 System.out.println("Annonce publiée !");
	}
	  // Consulter ses annonces
    public ArrayList<Annonce> consulterMesAnnonces() {
        return mesAnnonces;
    }
    // Consulter les annonces disponibles
    public void consulterAnnonces(ArrayList<Annonce> annoncesDisponibles) {
        for (Annonce a : annoncesDisponibles) {
            System.out.println(a);
        }
    }
    // Envoyer une demande
    public void envoyerDemande(Demande d) {
        mesDemandes.add(d);
        System.out.println("Demande envoyée avec succès !");
    }
    // Consulter  demandes
    public ArrayList<Demande> consulterDemandes() {
        return mesDemandes;
    }
    public void ajouterEcoPoints(int points) {
        this.ecoPoints += points;
    }
    // Consulter les EcoPoints
    public int consulterEcoPoints() {
        return ecoPoints;
    }
    // Consulter impact
    public void consulterImpact() {
        System.out.println("Consultation de votre impact écologique.");
    }

}
