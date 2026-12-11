package Models;

public class Vetement extends Objet {

    private String taille;
    private String couleur;
    private String matiere;
    private String typeVetement;

    public Vetement(String nom, String description, EtatObjet etat, double poids, String localisation,
                    String taille, String couleur, String matiere, String typeVetement) {
        super(nom, description, etat, poids, localisation);
        this.taille = taille;
        this.couleur = couleur;
        this.matiere = matiere;
        this.typeVetement = typeVetement;
    }

    @Override
    public String conseillerAction() {
        return switch (etat) {
            case NEUF, BON -> "Don à une association";
            case MOYEN     -> "Retouche puis don";
            case MAUVAIS   -> "Recyclage textile";
        };
    }

    public String getTaille() { return taille; }
    public void setTaille(String taille) { this.taille = taille; }

    public String getCouleur() { return couleur; }
    public void setCouleur(String couleur) { this.couleur = couleur; }

    public String getMatiere() { return matiere; }
    public void setMatiere(String matiere) { this.matiere = matiere; }

    public String getTypeVetement() { return typeVetement; }
    public void setTypeVetement(String typeVetement) { this.typeVetement = typeVetement; }

    @Override
    public String toString() {
        return super.toString() + " | " + typeVetement
                + " | taille " + taille
                + " | " + couleur
                + " | " + matiere;
    }
}

