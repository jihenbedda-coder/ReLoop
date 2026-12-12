package Models;

import java.time.LocalDate;
import java.util.ArrayList;

public class Annonce {

    private static int compteur = 0;

    // ----- Attributs du diagramme -----
    private int idAnnonce;
    private String titre;
    private String description;
    private LocalDate datePublication;
    private TypeOffre typeOffre;
    private StatutAnnonce statut = StatutAnnonce.EN_ATTENTE;

    // ----- Relation "Reçoit" : une Annonce reçoit 0..* Demandes (composition) -----
    private ArrayList<Demande> demandes = new ArrayList<>();

    // ----- Relations avec les classes de tes collègues (à activer à l'étape 3.5) -----
    // private Citoyen citoyen;  // le citoyen qui publie l'annonce
    // private Objet objet;     // l'objet concerné par l'annonce

    // ----- Constructeur -----
    public Annonce(String titre, String description, TypeOffre typeOffre) {
        compteur++;
        this.idAnnonce = compteur;
        this.titre = titre;
        this.description = description;
        this.typeOffre = typeOffre;
    }

    // ----- Méthodes du diagramme -----
    public void publier() {
        this.datePublication = LocalDate.now();
        this.statut = StatutAnnonce.EN_ATTENTE;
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
        demandes.add(d);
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
}