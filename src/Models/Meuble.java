package Models;

public class Meuble extends Objet {

    private String materiau;
    private Dimensions dimensions;
    private boolean demontable;

    public Meuble(String nom, String description, EtatObjet etat, double poids, String localisation,
                  String materiau, Dimensions dimensions, boolean demontable) {
        super(nom, description, etat, poids, localisation);
        this.materiau = materiau;
        this.dimensions = dimensions;
        this.demontable = demontable;
    }

    /** Un meuble en mauvais état reste réutilisable s'il est démontable (pièces récupérables). */
    @Override
    public boolean verifierReutilisation() {
        return super.verifierReutilisation() || (disponible && demontable);
    }

    @Override
    public String conseillerAction() {
        if (etat == EtatObjet.MAUVAIS) {
            return demontable ? "Démonter et récupérer les pièces" : "Recyclage (" + materiau + ")";
        }
        if (etat == EtatObjet.MOYEN) {
            return "Réparation puis don";
        }
        return "Don ou vente";
    }

    public String getMateriau() { return materiau; }
    public void setMateriau(String materiau) { this.materiau = materiau; }

    public Dimensions getDimensions() { return dimensions; }
    public void setDimensions(Dimensions dimensions) { this.dimensions = dimensions; }

    public boolean isDemontable() { return demontable; }
    public void setDemontable(boolean demontable) { this.demontable = demontable; }

    @Override
    public String toString() {
        return super.toString() + " | matériau : " + materiau
                + " | dimensions : " + dimensions
                + " | " + (demontable ? "démontable" : "non démontable");
    }
}
