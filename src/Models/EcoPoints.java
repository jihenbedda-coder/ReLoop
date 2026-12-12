package Models;

import java.time.LocalDate;
import java.util.ArrayList;

public class EcoPoints {
	private int nombrePoints;
    private final LocalDate date = LocalDate.now();

    public EcoPoints() {
    }

    public EcoPoints(int nombrePoints) {
        this.nombrePoints = nombrePoints;
    }

    // 5 points par kg
    public void attribuerPoints(Citoyen c, double poids) {
        if (poids <= 0) {
            System.out.println("Poids invalide !");
            return;
        }
        int points = (int) (poids * 5);
        c.ajouterEcoPoints(points);
        System.out.println(c.getNom() + " : " + points + " points gagnés (" + poids + " kg)");
    }

    public void consulterHistorique(Citoyen c) {
        if (c.getHistoriquePoints().isEmpty()) {
            System.out.println("Aucun historique disponible.");
            return;
        }
        System.out.println("Historique de " + c.getNom() + " :");
        for (EcoPoints e : c.getHistoriquePoints()) {
            System.out.println(e.date + " : " + e.nombrePoints + " points");
        }
    }

    public int calculerTotalPoints(Citoyen c) {
        return c.consulterEcoPoints();
    }

    public int getNombrePoints() {
        return nombrePoints;
    }
}
