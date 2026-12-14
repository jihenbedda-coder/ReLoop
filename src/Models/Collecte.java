package Models;

import java.time.LocalDate;

/** Collecte organisée par une association : date, lieu et objets recherchés. */
public class Collecte {

    private final int idCollecte;
    private final String titre;
    private final String description;
    private final LocalDate dateCollecte;
    private final String lieu;
    private final String objetsRecherches;
    private boolean ouverte;
    private Association association; // organisatrice (1)

    // Nouvelle collecte (l'identifiant est donné par la base)
    public Collecte(String titre, String description, LocalDate dateCollecte,
                    String lieu, String objetsRecherches) {
        this(0, titre, description, dateCollecte, lieu, objetsRecherches, true);
    }

    // CHARGEMENT depuis la base
    public Collecte(int idCollecte, String titre, String description, LocalDate dateCollecte,
                    String lieu, String objetsRecherches, boolean ouverte) {
        this.idCollecte = idCollecte;
        this.titre = titre;
        this.description = description;
        this.dateCollecte = dateCollecte;
        this.lieu = lieu;
        this.objetsRecherches = objetsRecherches;
        this.ouverte = ouverte;
    }

    public int getIdCollecte() { return idCollecte; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public LocalDate getDateCollecte() { return dateCollecte; }
    public String getLieu() { return lieu; }
    public String getObjetsRecherches() { return objetsRecherches; }
    public boolean isOuverte() { return ouverte; }
    public void setOuverte(boolean ouverte) { this.ouverte = ouverte; }
    public Association getAssociation() { return association; }
    public void setAssociation(Association association) { this.association = association; }

    @Override
    public String toString() {
        return "Collecte #" + idCollecte + " | " + titre + " | " + dateCollecte + " | " + lieu;
    }
}