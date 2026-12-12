// Package des classes modèles
package Models;

// Importations : gestion des dates et calcul du hashCode
import java.time.LocalDate;
import java.util.Objects;


public class Objet implements Reutilisable {

    /** Compteur pour garantir {unique} sur idObjet (remplacé plus tard par la base de données). */
    private static int compteurId = 0;

    // Attributs
    protected final int idObjet;
    protected String nom;
    protected String description;
    protected EtatObjet etat;
    protected double poids;          // en kg
    protected String localisation;
    protected final LocalDate dateAjout;
    protected boolean disponible = true;

    // Constructeur : vérifie les données puis crée l'objet
    public Objet(String nom, String description, EtatObjet etat, double poids, String localisation) {
        // Contrôles : nom et état obligatoires, poids positif
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'objet est obligatoire.");
        }
        if (etat == null) {
            throw new IllegalArgumentException("L'état de l'objet est obligatoire.");
        }
        if (poids <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement positif.");
        }
        // Initialisation : identifiant unique, valeurs reçues et date du jour
        this.idObjet = ++compteurId;
        this.nom = nom;
        this.description = description;
        this.etat = etat;
        this.poids = poids;
        this.localisation = localisation;
        this.dateAjout = LocalDate.now();
    }
 // CHARGEMENT depuis la base
    public Objet(int idObjet, String nom, String description, EtatObjet etat,
                 double poids, String localisation, LocalDate dateAjout, boolean disponible) {
        this.idObjet = idObjet;
        this.nom = nom;
        this.description = description;
        this.etat = etat;
        this.poids = poids;
        this.localisation = localisation;
        this.dateAjout = dateAjout;
        this.disponible = disponible;
    }

    //methodes

    // Indique si l'objet est encore disponible
    public boolean verifierDisponibilite() {
        return disponible;
    }

    // Affiche les informations de l'objet dans la console
    public void afficherDetails() {
        System.out.println(this);
    }

    /**  un objet disponible et qui n'est pas en mauvais état est réutilisable. */
    @Override
    public boolean verifierReutilisation() {
        return disponible && etat != EtatObjet.MAUVAIS;
    }

    /** Conseil générique, redéfini dans chaque sous-classe. */
    @Override
    public String conseillerAction() {
        return switch (etat) {
            case NEUF, BON -> "Don ou échange";
            case MOYEN     -> "Don après vérification";
            case MAUVAIS   -> "Recyclage";
        };
    }

    //  Getters / setters

    // Identifiant : lecture seule
    public int getIdObjet() { return idObjet; }

    // Nom : ne peut pas être vide
    public String getNom() { return nom; }
    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'objet est obligatoire.");
        }
        this.nom = nom;
    }

    // Description
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    // État : ne peut pas être null
    public EtatObjet getEtat() { return etat; }
    public void setEtat(EtatObjet etat) {
        if (etat == null) {
            throw new IllegalArgumentException("L'état de l'objet est obligatoire.");
        }
        this.etat = etat;
    }

    // Poids : doit rester positif
    public double getPoids() { return poids; }
    public void setPoids(double poids) {
        if (poids <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement positif.");
        }
        this.poids = poids;
    }

    // Localisation
    public String getLocalisation() { return localisation; }
    public void setLocalisation(String localisation) { this.localisation = localisation; }

    // Date d'ajout : lecture seule
    public LocalDate getDateAjout() { return dateAjout; }

    // Disponibilité
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }


    // Représentation de l'objet sous forme de texte
    @Override
    public String toString() {
        return getClass().getSimpleName() + " #" + idObjet
                + " | " + nom
                + " | état : " + etat
                + " | " + poids + " kg"
                + " | " + localisation
                + " | ajouté le " + dateAjout
                + " | " + (disponible ? "disponible" : "indisponible");
    }

    /** Deux objets sont égaux s'ils ont le même identifiant (idObjet est unique). */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Objet autre)) return false;
        return idObjet == autre.idObjet;
    }

    // Code de hachage
    @Override
    public int hashCode() {
        return Objects.hash(idObjet);
    }


}