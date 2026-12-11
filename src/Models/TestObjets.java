package Models;

import java.util.ArrayList;
import java.util.List;


public class TestObjets {

    public static void main(String[] args) {
        List<Objet> objets = new ArrayList<>();

        objets.add(new Meuble("Table basse", "Table en chêne", EtatObjet.BON, 12.5, "Tunis","Bois", new Dimensions(100, 50, 45), true));
        objets.add(new Meuble("Armoire", "Porte cassée", EtatObjet.MAUVAIS, 40, "Ariana","Aggloméré", new Dimensions(180, 60, 200), false));
        objets.add(new Vetement("Veste", "Veste d'hiver", EtatObjet.NEUF, 0.9, "Sousse","M", "Noir", "Laine", "Manteau"));
        objets.add(new Vetement("Jean", "Très usé", EtatObjet.MAUVAIS, 0.6, "Tunis","38", "Bleu", "Coton", "Pantalon"));
        objets.add(new EquipementElectronique("Ordinateur portable", "Écran fissuré", EtatObjet.MOYEN, 2.1,
                "Sfax", "Dell", "Latitude 5490", "Ordinateur", false, true));
        objets.add(new EquipementElectronique("Téléphone", "Ne s'allume plus", EtatObjet.MAUVAIS, 0.2,
                "Tunis", "Samsung", "A12", "Smartphone", false, true));

        // 1. Polymorphisme : chaque objet donne son propre conseil
        System.out.println("=== Détails et conseils ===");
        for (Objet o : objets) {
            o.afficherDetails();
            System.out.println("   -> réutilisable : " + o.verifierReutilisation()
                    + " | conseil : " + o.conseillerAction());
        }

        // 2. Utilisation via l'interface Reutilisable
        System.out.println("\n=== Via l'interface Reutilisable ===");
        Reutilisable r = objets.get(2);
        System.out.println(r.conseillerAction());

        // 3. Disponibilité
        Objet table = objets.get(0);
        table.setDisponible(false);
        System.out.println("\nTable disponible après réservation ? " + table.verifierDisponibilite());
        table.setDisponible(true); // annulation de la réservation

        // 4. Traitable : simulation (la vraie implémentation sera CentreRecyclage)
        Traitable centreTest = new Traitable() {
            @Override
            public boolean verifierObjet(Objet o) {
                return !o.verifierReutilisation();
            }
            @Override
            public void traiterObjet(Objet o) {
                if (verifierObjet(o)) {
                    o.setDisponible(false);
                    System.out.println("Traité : " + o.getNom());
                } else {
                    System.out.println("Refusé (encore réutilisable) : " + o.getNom());
                }
            }
        };
        System.out.println("\n=== Traitement ===");
        objets.forEach(centreTest::traiterObjet);

        // 5. Validation des données
        System.out.println("\n=== Validation ===");
        try {
            new Vetement("Pull", "", EtatObjet.BON, -1, "Tunis", "S", "Rouge", "Laine", "Pull");
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur attendue : " + e.getMessage());
        }

        // 6. Unicité des identifiants
        long idsDistincts = objets.stream().map(Objet::getIdObjet).distinct().count();
        System.out.println("Identifiants uniques : " + (idsDistincts == objets.size()));
    }
}
