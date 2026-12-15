package Models;

import java.time.LocalDate;

public class Vetement extends Objet {

    
    private String taille;
    private String couleur;
    private String matiere;
    private String typeVetement;

    public Vetement(String nom, String description, EtatObjet etat, double poids, String localisation,
                    String taille, String couleur, String matiere, String typeVetement) {
        // On construit d'abord la partie héritée (id, nom, état, poids...)
        super(nom, description, etat, poids, localisation);
        //  Puis on initialise les attributs propres au vêtement
        this.taille = taille;
        this.couleur = couleur;
        this.matiere = matiere;
        this.typeVetement = typeVetement;
    }

    

    // CHARGEMENT depuis la base
    public Vetement(int idObjet, String nom, String description, EtatObjet etat, double poids,
                    String localisation, LocalDate dateAjout, boolean disponible,
                    String taille, String couleur, String matiere, String typeVetement) {
        super(idObjet, nom, description, etat, poids, localisation, dateAjout, disponible);
        this.taille = taille;
        this.couleur = couleur;
        this.matiere = matiere;
        this.typeVetement = typeVetement;
    }

    /** Un texte est valide s'il n'est pas null et pas vide (espaces ignorés). */
    private boolean texteValide(String texte) {
        return texte != null && !texte.trim().equals("");
    }

    

    /** Conseil propre aux vêtements, selon l'état (switch sur l'énumération EtatObjet). */
    @Override
    public String conseillerAction() {
        switch (etat) {
            case NEUF:
            case BON:
                return "Don à une association";
            case MOYEN:
                return "Retouche puis don";
            default:
                return "Recyclage textile";
        }
    }

    

    /** Un vêtement est donnable s'il est disponible et en bon état (NEUF ou BON). */
    public boolean estDonnable() {
        return disponible && (etat == EtatObjet.NEUF || etat == EtatObjet.BON);
    }

   

    // La saisie à la création sera vérifiée dans l'interface JavaFX.

    public String getTaille() { return taille; }
    public boolean setTaille(String taille) {
        if (texteValide(taille)) {
            this.taille = taille;
            return true;
        }
        return false;
    }

    public String getCouleur() { return couleur; }
    public boolean setCouleur(String couleur) {
        if (texteValide(couleur)) {
            this.couleur = couleur;
            return true;
        }
        return false;
    }

    public String getMatiere() { return matiere; }
    public boolean setMatiere(String matiere) {
        if (texteValide(matiere)) {
            this.matiere = matiere;
            return true;
        }
        return false;
    }

    public String getTypeVetement() { return typeVetement; }
    public boolean setTypeVetement(String typeVetement) {
        if (texteValide(typeVetement)) {
            this.typeVetement = typeVetement;
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return super.toString() + " | " + typeVetement
                + " | taille " + taille
                + " | " + couleur
                + " | " + matiere;
    }
}