package Models;

import java.util.ArrayList;

public class Citoyen extends Utilisateur  {
	 // ecoPoints est dérivé (/) : somme des entrées EcoPoints
    private final ArrayList<EcoPoints> historiquePoints = new ArrayList<>();
    private final ArrayList<Annonce> mesAnnonces = new ArrayList<>();
    private final ArrayList<Demande> mesDemandes = new ArrayList<>();
    private final Impact impact = new Impact();

    public Citoyen(int idUtilisateur, String nom, String prenom, String email, String motDePasse,
                   String telephone, Adresse adresse) throws Exception {
        super(idUtilisateur, nom, prenom, email, motDePasse, telephone, adresse);
    }

    // CHARGEMENT depuis la base
    public Citoyen(int idUtilisateur, String nom, String prenom, String email,
                   String motDePasseHash, String telephone, Adresse adresse,
                   boolean compteBloque, int ecoPoints) {
        super(idUtilisateur, nom, prenom, email, motDePasseHash, telephone, adresse, compteBloque);
        if (ecoPoints > 0) {
            ajouterEcoPoints(ecoPoints);
        }
    }

    public void publierAnnonce(Annonce a) {
        if (a == null || mesAnnonces.contains(a)) {
            return;
        }
        a.setCitoyen(this);
        a.publier();
        mesAnnonces.add(a);
        System.out.println("Annonce publiée !");
    }

    public ArrayList<Annonce> consulterMesAnnonces() {
        return mesAnnonces;
    }

    // Consulter les annonces disponibles
    public ArrayList<Annonce> consulterAnnonces() {
        return Annonce.getAnnoncesActives();
    }

    public void envoyerDemande(Demande d) {
        if (d == null || mesDemandes.contains(d)) {
            return;
        }
        d.setCitoyen(this);
        d.envoyer();
        mesDemandes.add(d);
        System.out.println("Demande envoyée avec succès !");
    }

    public ArrayList<Demande> consulterDemandes() {
        return mesDemandes;
    }

    public void ajouterEcoPoints(EcoPoints e) {
        historiquePoints.add(e);
    }

    public void ajouterEcoPoints(int points) {
        ajouterEcoPoints(new EcoPoints(points));
    }

    public ArrayList<EcoPoints> getHistoriquePoints() {
        return new ArrayList<>(historiquePoints);
    }

    public int consulterEcoPoints() {
        int total = 0;
        for (EcoPoints e : historiquePoints) {
            total += e.getNombrePoints();
        }
        return total;
    }

    public int getEcoPoints() {
        return consulterEcoPoints();
    }

    public Impact consulterImpact() {
        return impact;
    }
}
}
