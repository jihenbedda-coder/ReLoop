package Models;

public interface Reutilisable {

    boolean verifierReutilisation();
    String conseillerAction();
}
//guider l’utilisateur : chaque type d’objet répond à sa façon,
// par exemple « réparer » pour un appareil en panne,
// « donner » pour un vêtement en bon état ou « recycler »
// pour un meuble trop abîmé