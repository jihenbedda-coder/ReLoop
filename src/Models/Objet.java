package Models;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Classe mère de tous les objets déposés sur Reloop.
 * Les attributs sont "protected"  pour être
 * accessibles directement par les sous-classes.
 */
public class Objet implements Reutilisable {

    /** Compteur pour garantir {unique} sur idObjet (remplacé plus tard par la base de données). */
    private static int compteurId = 0;

    protected final int idObjet;
    protected String nom;
    protected String description;
    protected EtatObjet etat;
    protected double poids;          // en kg
    protected String localisation;
    protected final LocalDate dateAjout;
    protected boolean disponible = true;

    public Objet(String nom, String description, EtatObjet etat, double poids, String localisation) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'objet est obligatoire.");
        }
        if (etat == null) {
            throw new IllegalArgumentException("L'état de l'objet est obligatoire.");
        }
        if (poids <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement positif.");
        }
        this.idObjet = ++compteurId;
        this.nom = nom;
        this.description = description;
        this.etat = etat;
        this.poids = poids;
        this.localisation = localisation;
        this.dateAjout = LocalDate.now();
    }

    // ---------- Méthodes du diagramme ----------

    public boolean verifierDisponibilite() {
        return disponible;
    }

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

    // ---------- Getters / setters ----------

    public int getIdObjet() { return idObjet; }

    public String getNom() { return nom; }
    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'objet est obligatoire.");
        }
        this.nom = nom;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public EtatObjet getEtat() { return etat; }
    public void setEtat(EtatObjet etat) {
        if (etat == null) {
            throw new IllegalArgumentException("L'état de l'objet est obligatoire.");
        }
        this.etat = etat;
    }

    public double getPoids() { return poids; }
    public void setPoids(double poids) {
        if (poids <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement positif.");
        }
        this.poids = poids;
    }

    public String getLocalisation() { return localisation; }
    public void setLocalisation(String localisation) { this.localisation = localisation; }

    public LocalDate getDateAjout() { return dateAjout; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    // ---------- Méthodes utilitaires ----------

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

    @Override
    public int hashCode() {
        return Objects.hash(idObjet);
    }


}
