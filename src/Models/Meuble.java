package Models;

import java.time.LocalDate;

// Meuble hérite de la classe mère Objet
public class Meuble extends Objet {

    // Attributs propres au meuble
    private String materiau;
    private Dimensions dimensions;
    private boolean demontable;

    // Constructeur : crée un meuble avec les infos générales et spécifiques
    public Meuble(String nom, String description, EtatObjet etat, double poids, String localisation,
                  String materiau, Dimensions dimensions, boolean demontable) {
        // Appel du constructeur de la classe mère Objet
        super(nom, description, etat, poids, localisation);
        // Initialisation des attributs du meuble
        this.materiau = materiau;
        this.dimensions = dimensions;
        this.demontable = demontable;
    }

    // CHARGEMENT depuis la base
    public Meuble(int idObjet, String nom, String description, EtatObjet etat, double poids,
                  String localisation, LocalDate dateAjout, boolean disponible,
                  String materiau, Dimensions dimensions, boolean demontable) {
        super(idObjet, nom, description, etat, poids, localisation, dateAjout, disponible);
        this.materiau = materiau;
        this.dimensions = dimensions;
        this.demontable = demontable;
    }

    /** Un meuble en mauvais état reste réutilisable s'il est démontable (pièces récupérables). */
    @Override
    public boolean verifierReutilisation() {
        return super.verifierReutilisation() || (disponible && demontable);
    }

    // Conseille une action selon l'état du meuble
    @Override
    public String conseillerAction() {
        // Mauvais état : démonter si possible, sinon recycler
        if (etat == EtatObjet.MAUVAIS) {
            return demontable ? "Démonter et récupérer les pièces" : "Recyclage (" + materiau + ")";
        }
        // État moyen : réparer avant de donner
        if (etat == EtatObjet.MOYEN) {
            return "Réparation puis don";
        }
        // Neuf ou bon état
        return "Don ou vente";
    }

    // Getters / setters : lire et modifier les attributs du meuble
    public String getMateriau() { return materiau; }
    public void setMateriau(String materiau) { this.materiau = materiau; }

    public Dimensions getDimensions() { return dimensions; }
    public void setDimensions(Dimensions dimensions) { this.dimensions = dimensions; }

    public boolean isDemontable() { return demontable; }
    public void setDemontable(boolean demontable) { this.demontable = demontable; }

    // Texte d'affichage : infos de Objet + infos du meuble
    @Override
    public String toString() {
        return super.toString() + " | matériau : " + materiau
                + " | dimensions : " + dimensions
                + " | " + (demontable ? "démontable" : "non démontable");
    }
}