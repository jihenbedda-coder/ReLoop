package Models;

import java.time.LocalDate;


public class Traitement {
	private LocalDate dateTraitement;
    private double quantiteKg;
    private StatutTraitement statut;

    // Constructeur
    public Traitement(double quantiteKg, StatutTraitement statut) {

        this.dateTraitement = LocalDate.now();
        this.quantiteKg = quantiteKg;
        this.statut = statut;
    }

    // Getters
    public LocalDate getDateTraitement() {
        return dateTraitement;
    }

    public double getQuantiteKg() {
        return quantiteKg;
    }

    public StatutTraitement getStatut() {
        return statut;
    }

    // Setters
    public void setDateTraitement(LocalDate dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public void setQuantiteKg(double quantiteKg) {
        if (quantiteKg > 0) {
            this.quantiteKg = quantiteKg;
        }
    }

    public void setStatut(StatutTraitement statut) {
        this.statut = statut;
    }

    // Afficher les informations du traitement
    public void afficherTraitement() {
        System.out.println("Date : " + dateTraitement);
        System.out.println("Quantité : " + quantiteKg + " kg");
        System.out.println("Statut : " + statut);
    }
}
