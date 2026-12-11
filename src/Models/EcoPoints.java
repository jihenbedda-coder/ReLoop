package Models;

import java.util.ArrayList;

public class EcoPoints {

    private int nombrePoints;
    private ArrayList<Citoyen> citoyens;
    private ArrayList<ArrayList<Integer>>historiques;

    // Constructeur
    public EcoPoints() {
    	nombrePoints=0;
    	citoyens = new ArrayList<>();
        historiques = new ArrayList<>();
    }

    // Attribuer des points selon le poids
    public void attribuerPoints(Citoyen c, double poids) {
    	if (poids <= 0) {
            System.out.println("Poids invalide !");
            return;
        }

        int points = (int) (poids * 5);
        int indice = citoyens.indexOf(c);

     // Si le citoyen n'existe pas encore
        if (indice == -1) {
            citoyens.add(c);
            historiques.add(new ArrayList<Integer>());
            indice = citoyens.size() - 1;
        }

        historiques.get(indice).add(points);

        System.out.println("Citoyen : " + c.getNom());
        System.out.println("Poids recyclé : " + poids + " kg");
        System.out.println("Points gagnés : " + points);
        c.ajouterEcoPoints(points);
    }
    // Consulter l'historique
    public void consulterHistorique(Citoyen c) {

    	int indice = citoyens.indexOf(c);

        if (indice == -1) {
            System.out.println("Aucun historique disponible.");
            return;
        }

        System.out.println("Historique de " + c.getNom() + " :");

        for (int p : historiques.get(indice)) {
            System.out.println(p + " points");
        }
    }

    // Calculer le total des points
    public int calculerTotalPoints(Citoyen c) {
    	int indice = citoyens.indexOf(c);

        if (indice != -1) {
            for (int p : historiques.get(indice)) {
                nombrePoints += p;
            }
        }

        return nombrePoints;
    }
}
