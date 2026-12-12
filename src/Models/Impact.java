package Models;
import java.time.LocalDate;
import java.util.ArrayList;

public class Impact {
	private int idImpact;
    private double quantiteDechetsEvites;
    private double quantiteCO2Evitee;
    private int nombreObjetsReutilises;
    private int nombreObjetsRecycles;
    private LocalDate dateCalcul;

    private static int compteur = 0;

    // comptabilise 0..* objets
    private final ArrayList<Objet> objets = new ArrayList<>();

    // Constructeur
    public Impact() {
        compteur++;
        idImpact = compteur;

        quantiteDechetsEvites = 0;
        quantiteCO2Evitee = 0;
        nombreObjetsReutilises = 0;
        nombreObjetsRecycles = 0;
        dateCalcul = LocalDate.now();
    }

    // Calculer la quantité de déchets évités
    public double calculerDechetsEvites() {
        return quantiteDechetsEvites;
    }

    // Calculer la quantité de CO2 évitée
    public double calculerCO2Evite() {
        return quantiteCO2Evitee;
    }

    // Calculer l'impact total
    public double calculerImpactTotal() {
        return quantiteDechetsEvites + quantiteCO2Evitee;
    }

    // Mettre à jour l'impact à partir d'un objet
    public void mettreAJourImpact(Objet o) {

        if (o != null && objets.contains(o)) {
            return; // déjà comptabilisé
        }

        if (o == null) {
            System.out.println("Objet invalide !");
            return;
        }

        double poids = o.getPoids();

        if (poids <= 0) {
            System.out.println("Poids invalide !");
            return;
        }

        if (o.verifierReutilisation()) {
            nombreObjetsReutilises++;
        } else {
            nombreObjetsRecycles++;
        }

        objets.add(o);
        quantiteDechetsEvites += poids;

        quantiteCO2Evitee += poids * 2;

        dateCalcul = LocalDate.now();
    }

    // Afficher les statistiques
    public void afficherStatistiques() {

        System.out.println("===== IMPACT ENVIRONNEMENTAL =====");
        System.out.println("ID Impact : " + idImpact);
        System.out.println("Date : " + dateCalcul);

        System.out.println("Objets réutilisés : "
                + nombreObjetsReutilises);

        System.out.println("Objets recyclés : "
                + nombreObjetsRecycles);

        System.out.println("Déchets évités : "
                + calculerDechetsEvites() + " kg");

        System.out.println("CO2 évité : "
                + calculerCO2Evite() + " kg");

        System.out.println("Impact total : "
                + calculerImpactTotal());
    }

}
