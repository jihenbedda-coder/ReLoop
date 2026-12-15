package View;

import Models.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import static View.Ui.*;

/** Choix de la catégorie d'un objet (vêtement, meuble, équipement électronique) et de ses caractéristiques. */
final class ChampsObjet {
    private static final String VETEMENT = "Vêtement", MEUBLE = "Meuble", EQUIPEMENT = "Équipement électronique";

    private final ComboBox<String> categorie = combo(VETEMENT, MEUBLE, EQUIPEMENT);

    // vêtement
    private final TextField taille = texte("Taille (ex : M, 38)"), couleur = texte("Couleur"),
            matiere = texte("Matière"), typeVetement = texte("Type (ex : Manteau, Pantalon)");
    // meuble
    private final TextField materiau = texte("Matériau (ex : Bois)"), longueur = texte("Longueur (cm)"),
            largeur = texte("Largeur (cm)"), hauteur = texte("Hauteur (cm)");
    private final CheckBox demontable = new CheckBox("Démontable");
    // équipement électronique
    private final TextField marque = texte("Marque"), modele = texte("Modèle"),
            typeEquipement = texte("Type (ex : Smartphone, Ordinateur)");
    private final CheckBox fonctionnel = new CheckBox("L'appareil fonctionne"),
            batterie = new CheckBox("Contient une batterie");

    private final VBox boiteVetement = formulaire(taille, couleur, matiere, typeVetement);
    private final VBox boiteMeuble = formulaire(materiau, longueur, largeur, hauteur, demontable);
    private final VBox boiteEquipement = formulaire(marque, modele, typeEquipement, fonctionnel, batterie);
    private final VBox noeud = formulaire(categorie, boiteVetement, boiteMeuble, boiteEquipement);

    ChampsObjet() {
        for (VBox b : new VBox[] { boiteVetement, boiteMeuble, boiteEquipement })
            b.managedProperty().bind(b.visibleProperty());
        fonctionnel.setSelected(true);
        categorie.setOnAction(e -> afficher());
        afficher();
    }

    /** Le bloc à insérer dans le formulaire. */
    VBox noeud() { return noeud; }

    private void afficher() {
        String c = categorie.getValue();
        boiteVetement.setVisible(VETEMENT.equals(c));
        boiteMeuble.setVisible(MEUBLE.equals(c));
        boiteEquipement.setVisible(EQUIPEMENT.equals(c));
    }

    /** Crée l'objet de la bonne catégorie ; lève IllegalArgumentException si une caractéristique manque. */
    Objet creer(String nom, String desc, EtatObjet etat, double kg, String lieu) {
        String c = categorie.getValue();
        if (MEUBLE.equals(c)) {
            String mat = obligatoire(materiau, "le matériau");
            Dimensions dim = new Dimensions(nombre(longueur, "la longueur"),
                    nombre(largeur, "la largeur"), nombre(hauteur, "la hauteur"));
            return new Meuble(nom, desc, etat, kg, lieu, mat, dim, demontable.isSelected());
        }
        if (EQUIPEMENT.equals(c)) {
            return new EquipementElectronique(nom, desc, etat, kg, lieu,
                    obligatoire(marque, "la marque"), obligatoire(modele, "le modèle"),
                    obligatoire(typeEquipement, "le type d'équipement"),
                    fonctionnel.isSelected(), batterie.isSelected());
        }
        return new Vetement(nom, desc, etat, kg, lieu,
                obligatoire(taille, "la taille"), obligatoire(couleur, "la couleur"),
                obligatoire(matiere, "la matière"), obligatoire(typeVetement, "le type de vêtement"));
    }

    void vider() {
        for (TextField f : new TextField[] { taille, couleur, matiere, typeVetement, materiau, longueur,
                largeur, hauteur, marque, modele, typeEquipement }) f.clear();
        demontable.setSelected(false);
        fonctionnel.setSelected(true);
        batterie.setSelected(false);
    }

    private static String obligatoire(TextField f, String quoi) {
        String s = f.getText().trim();
        if (s.isEmpty()) throw new IllegalArgumentException("Saisissez " + quoi + ".");
        return s;
    }

    private static double nombre(TextField f, String quoi) {
        try {
            return Double.parseDouble(f.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Saisissez " + quoi + " (nombre).");
        }
    }
}