package Models;

import java.time.LocalDate;

public class Demande {

    // Compteur partagé par toutes les demandes : sert à fabriquer des id uniques
    private static int compteur = 0;


    private int idDemande;
    private LocalDate dateDemande;
    private String message;
    private StatutDemande statut = StatutDemande.EN_ATTENTE;
    private TypeDemande typeDemande;

    private Citoyen citoyen;        // envoie (1)
    private Partenaire partenaire;  // 0..1
    private Annonce annonce;        // annonce qui reçoit la demande

    // ----- Constructeur -----
    public Demande(String message, TypeDemande typeDemande) {
        compteur++;
        this.idDemande = compteur;
        this.dateDemande = LocalDate.now();
        this.message = message;
        this.typeDemande = typeDemande;
    }
 // CHARGEMENT depuis la base
    public Demande(int idDemande, LocalDate dateDemande, String message,
                   StatutDemande statut, TypeDemande typeDemande) {
        this.idDemande = idDemande;
        this.dateDemande = dateDemande;
        this.message = message;
        this.statut = statut;
        this.typeDemande = typeDemande;
    }

    // ----- Méthodes du diagramme -----
    public void envoyer() {
        this.dateDemande = LocalDate.now();
        this.statut = StatutDemande.EN_ATTENTE;
    }

    public void accepter() {
        if (statut == StatutDemande.EN_ATTENTE) {
            statut = StatutDemande.ACCEPTEE;
        }
    }

    public void refuser() {
        if (statut == StatutDemande.EN_ATTENTE) {
            statut = StatutDemande.REFUSEE;
        }
    }

    public void annuler() {
        if (statut == StatutDemande.EN_ATTENTE) {
            statut = StatutDemande.ANNULEE;
        }
    }

    public StatutDemande consulterStatut() {
        return statut;
    }

    // ----- Getters / Setters -----
    public int getIdDemande() {
        return idDemande;
    }

    public LocalDate getDateDemande() {
        return dateDemande;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public TypeDemande getTypeDemande() {
        return typeDemande;
    }

    public void setTypeDemande(TypeDemande typeDemande) {
        this.typeDemande = typeDemande;
    }

    public Citoyen getCitoyen() { return citoyen; }
    public void setCitoyen(Citoyen citoyen) { this.citoyen = citoyen; }
    public Partenaire getPartenaire() { return partenaire; }
    public void setPartenaire(Partenaire partenaire) { this.partenaire = partenaire; }
    public Annonce getAnnonce() { return annonce; }
    public void setAnnonce(Annonce annonce) { this.annonce = annonce; }
}
