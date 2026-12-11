package Models;

import java.time.LocalDate;

public class Don {

    // ----- Attribut du diagramme -----
    private LocalDate dateReception;

    // ----- Relations avec les classes de tes collègues (à activer à l'étape 3.5) -----
    // private Objet objet;              // l'objet donné
    // private Association association;  // l'association qui reçoit le don
    // private Citoyen citoyen;          // 0..1 : le citoyen concerné

    // ----- Constructeurs -----
    public Don() {
        this.dateReception = LocalDate.now();
    }

    public Don(LocalDate dateReception) {
        this.dateReception = dateReception;
    }

    // ----- Getter / Setter -----
    public LocalDate getDateReception() {
        return dateReception;
    }

    public void setDateReception(LocalDate dateReception) {
        this.dateReception = dateReception;
    }
}