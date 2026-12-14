package Models;

import java.time.LocalDate;
import java.util.ArrayList;

public class Annonce {

    private static int compteur = 0;

    // toutes les annonces publiées (remplacé plus tard par la base)
    private static final ArrayList<Annonce> publiees = new ArrayList<>();

    // ----- Attributs du diagramme -----
    private int idAnnonce;
    private String titre;
    private String description;
    private LocalDate datePublication;
    private TypeOffre typeOffre;
    private StatutAnnonce statut = StatutAnnonce.EN_ATTENTE;

    // ----- Relation "Reçoit" : une Annonce reçoit 0..* Demandes (composition) -----
    private ArrayList<Demande> demandes = new ArrayList<>();

    private Citoyen citoyen;              // publie (1), fixé par publierAnnonce
    private final Objet objet;            // l'objet concerné (1)
    private Administrateur moderateur;    // modère (0..1)
    private Integer idCollecte;           // 0..1 : collecte à laquelle ce don est destiné

    // ----- Constructeur -----
    public Annonce(String titre, String description, TypeOffre typeOffre, Objet objet) {
        if (objet == null) {
            throw new IllegalArgumentException("Une annonce concerne obligatoirement un objet.");
        }
        compteur++;
        this.idAnnonce = compteur;
        this.titre = titre;
        this.description = description;
        this.typeOffre = typeOffre;
        this.objet = objet;
    }
 // CHARGEMENT depuis la base
    public Annonce(int idAnnonce, String titre, String description, LocalDate datePublication,
            TypeOffre typeOffre, StatutAnnonce statut, Objet objet) {
		 this.idAnnonce = idAnnonce;
		 this.titre = titre;
		 this.description = description;
		 this.datePublication = datePublication;
		 this.typeOffre = typeOffre;
		 this.statut = statut;
		 this.objet = objet;
}

    // ----- Méthodes du diagramme -----
    public void publier() {
        this.datePublication = LocalDate.now();
        this.statut = StatutAnnonce.EN_ATTENTE;
        if (!publiees.contains(this)) {
            publiees.add(this);
        }
    }

    public void modifierAnnonce(String titre, String description, TypeOffre typeOffre) {
        if (statut != StatutAnnonce.CLOTUREE) {
            this.titre = titre;
            this.description = description;
            this.typeOffre = typeOffre;
        }
    }

    public void supprimerAnnonce() {
        demandes.clear();
        statut = StatutAnnonce.CLOTUREE;
    }

    public ArrayList<Demande> consulterDemandes() {
        return demandes;
    }

    public StatutAnnonce consulterStatut() {
        return statut;
    }

    // ----- Méthode ajoutée pour remplir la liste des demandes -----
    public void ajouterDemande(Demande d) {
        if (d != null && !demandes.contains(d)) {
            d.setAnnonce(this);
            demandes.add(d);
        }
    }

    // ----- Getters / Setter -----
    public int getIdAnnonce() {
        return idAnnonce;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDatePublication() {
        return datePublication;
    }

    public TypeOffre getTypeOffre() {
        return typeOffre;
    }

    public void setStatut(StatutAnnonce statut) {
        this.statut = statut;
    }

    public static ArrayList<Annonce> getAnnoncesActives() {
        ArrayList<Annonce> actives = new ArrayList<>();
        for (Annonce a : publiees) {
            if (a.statut == StatutAnnonce.ACTIVE) {
                actives.add(a);
            }
        }
        return actives;
    }

    public Citoyen getCitoyen() { return citoyen; }
    public void setCitoyen(Citoyen citoyen) { this.citoyen = citoyen; }
    public Objet getObjet() { return objet; }
    public Administrateur getModerateur() { return moderateur; }
    public void setModerateur(Administrateur moderateur) { this.moderateur = moderateur; }
    public Integer getIdCollecte() { return idCollecte; }
    public void setIdCollecte(Integer idCollecte) { this.idCollecte = idCollecte; }

    @Override
    public String toString() {
        return "Annonce #" + idAnnonce + " | " + titre + " | " + typeOffre + " | " + statut;
    }
}
