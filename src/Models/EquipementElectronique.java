package Models;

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

    /** Un appareil n'est réutilisable tel quel que s'il fonctionne. */
    @Override
    public boolean verifierReutilisation() {
        return super.verifierReutilisation() && fonctionnel;
    }

    @Override
    public String conseillerAction() {
        if (fonctionnel && etat != EtatObjet.MAUVAIS) {
            return "Don ou vente";
        }
        if (etat != EtatObjet.MAUVAIS) {
            return "Réparation";
        }
        return presenceBatterie
                ? "Retirer la batterie puis recyclage DEEE"
                : "Recyclage DEEE";
    }

    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }

    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }

    public String getTypeEquipement() { return typeEquipement; }
    public void setTypeEquipement(String typeEquipement) { this.typeEquipement = typeEquipement; }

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


