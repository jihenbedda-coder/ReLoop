package Models;

public record Dimensions(double longueur, double largeur, double hauteur) {
    public Dimensions {
        if (longueur <= 0 || largeur <= 0 || hauteur <= 0) {
            throw new IllegalArgumentException("Les dimensions doivent être strictement positives.");
        }
    }

    public double volume() {
        return longueur * largeur * hauteur;
    }

    @Override
    public String toString() {
        return longueur + " x " + largeur + " x " + hauteur + " cm";
    }
}
