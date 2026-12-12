package Models;

import java.time.LocalDate;

public class Don {

    // ----- Attribut du diagramme -----
    private LocalDate dateReception;

    private final Objet objet;              // l'objet donné
    private final Association association;  // l'association qui reçoit
    private final Citoyen citoyen;          // 0..1 : le donateur

    // ----- Constructeur -----
    public Don(Objet objet, Association association, Citoyen citoyen) {
        this.objet = objet;
        this.association = association;
        this.citoyen = citoyen;
        this.dateReception = LocalDate.now();
    }

    public Objet getObjet() { return objet; }
    public Association getAssociation() { return association; }
    public Citoyen getCitoyen() { return citoyen; }

    // ----- Getter / Setter -----
    public LocalDate getDateReception() {
        return dateReception;
    }

    public void setDateReception(LocalDate dateReception) {
        this.dateReception = dateReception;
    }
}
