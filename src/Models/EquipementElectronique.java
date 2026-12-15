package Models;

import java.time.LocalDate;

public class EquipementElectronique extends Objet {

    
    private String marque;
    private String modele;
    private String typeEquipement;
    private boolean fonctionnel;
    private boolean presenceBatterie;

    public EquipementElectronique(String nom, String description, EtatObjet etat, double poids,
                                  String localisation, String marque, String modele,
                                  String typeEquipement, boolean fonctionnel, boolean presenceBatterie) {
        super(nom, description, etat, poids, localisation);
        this.marque = marque;
        this.modele = modele;
        this.typeEquipement = typeEquipement;
        this.fonctionnel = fonctionnel;
        this.presenceBatterie = presenceBatterie;
    }

    

    // CHARGEMENT depuis la base
    public EquipementElectronique(int idObjet, String nom, String description, EtatObjet etat, double poids,
                                  String localisation, LocalDate dateAjout, boolean disponible,
                                  String marque, String modele, String typeEquipement,
                                  boolean fonctionnel, boolean presenceBatterie) {
        super(idObjet, nom, description, etat, poids, localisation, dateAjout, disponible);
        this.marque = marque;
        this.modele = modele;
        this.typeEquipement = typeEquipement;
        this.fonctionnel = fonctionnel;
        this.presenceBatterie = presenceBatterie;
    }

    /** Un texte est valide s'il n'est pas null et pas vide (espaces ignorés). */
    private boolean texteValide(String texte) {
        return texte != null && !texte.trim().equals("");
    }

    

    /** Un appareil n'est réutilisable tel quel que s'il fonctionne (en plus de la règle du parent). */
    @Override
    public boolean verifierReutilisation() {
        return super.verifierReutilisation() && fonctionnel;
    }

    @Override
    public String conseillerAction() {
        if (fonctionnel && etat != EtatObjet.MAUVAIS) {
            return "Don ou vente";
        } else if (etat != EtatObjet.MAUVAIS) {
            return "Réparation";
        } else if (presenceBatterie) {
            return "Retirer la batterie puis recyclage DEEE";
        } else {
            return "Recyclage DEEE";
        }
    }

    // ---------- Méthode propre à EquipementElectronique ----------

    /** Un appareil en panne qui contient une batterie doit être manipulé avec précaution au recyclage. */
    public boolean estDangereux() {
        return presenceBatterie && !fonctionnel;
    }

    // ---------- Getters / setters ----------

    public String getMarque() { return marque; }
    public boolean setMarque(String marque) {
        if (texteValide(marque)) {
            this.marque = marque;
            return true;
        }
        return false;
    }

    public String getModele() { return modele; }
    public boolean setModele(String modele) {
        if (texteValide(modele)) {
            this.modele = modele;
            return true;
        }
        return false;
    }

    public String getTypeEquipement() { return typeEquipement; }
    public boolean setTypeEquipement(String typeEquipement) {
        if (texteValide(typeEquipement)) {
            this.typeEquipement = typeEquipement;
            return true;
        }
        return false;
    }

    public boolean isFonctionnel() { return fonctionnel; }
    public void setFonctionnel(boolean fonctionnel) { this.fonctionnel = fonctionnel; }

    public boolean isPresenceBatterie() { return presenceBatterie; }
    public void setPresenceBatterie(boolean presenceBatterie) { this.presenceBatterie = presenceBatterie; }

    @Override
    public String toString() {
        return super.toString() + " | " + typeEquipement
                + " " + marque + " " + modele
                + " | " + (fonctionnel ? "fonctionnel" : "en panne")
                + (presenceBatterie ? " | contient une batterie" : "");
    }
}