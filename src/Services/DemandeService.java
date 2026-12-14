package Services;
import DAO.*;
import Models.*;
import java.util.ArrayList;
import java.util.List;

public class DemandeService {
    private final DemandeDAO demandes = new DemandeDAO();
    private final AnnonceDAO annonces = new AnnonceDAO();

    public void envoyer(Citoyen c, Annonce a, String message, TypeDemande type) throws Exception {
        if (a == null || type == null) throw new IllegalArgumentException("Choisissez une annonce et un type.");
        if (a.consulterStatut() != StatutAnnonce.ACTIVE) throw new IllegalStateException("Annonce non active.");
        // dons et recyclage : réservés aux partenaires (association / centre de recyclage)
        if (a.getTypeOffre() == TypeOffre.DON || a.getTypeOffre() == TypeOffre.RECYCLAGE)
            throw new IllegalStateException("Cette annonce est réservée aux partenaires.");
        if (a.getCitoyen().getIdUtilisateur() == c.getIdUtilisateur())
            throw new IllegalStateException("C'est votre propre annonce.");
        for (Demande d : demandes.listerParAnnonce(a.getIdAnnonce()))
            if (d.getCitoyen().getIdUtilisateur() == c.getIdUtilisateur() && d.consulterStatut() == StatutDemande.EN_ATTENTE)
                throw new IllegalStateException("Demande déjà envoyée.");
        demandes.inserer(new Demande(message, type), c.getIdUtilisateur(), null, a.getIdAnnonce());
    }

    /** Demandes en attente sur les annonces actives du citoyen. */
    public List<Demande> recues(Citoyen c) throws Exception {
        List<Demande> res = new ArrayList<>();
        for (Annonce a : annonces.listerAnnoncesActives())
            if (a.getCitoyen().getIdUtilisateur() == c.getIdUtilisateur())
                for (Demande d : demandes.listerParAnnonce(a.getIdAnnonce()))
                    if (d.consulterStatut() == StatutDemande.EN_ATTENTE) res.add(d);
        return res;
    }

    public void refuser(Demande d) throws Exception {
        demandes.changerStatut(d.getIdDemande(), StatutDemande.REFUSEE);
    }

    /** Accepte : refuse les autres, clôture l'annonce, réserve l'objet, attribue les points. */
    public void accepter(Demande d) throws Exception {
        Annonce a = d.getAnnonce();
        Tx.run(x -> {
            Tx.reserver(x, a.getObjet().getIdObjet());
            demandes.changerStatut(d.getIdDemande(), StatutDemande.ACCEPTEE);
            Tx.update(x, "UPDATE demandes SET statut='REFUSEE' WHERE id_annonce=? AND statut='EN_ATTENTE'", a.getIdAnnonce());
            annonces.supprimer(a.getIdAnnonce()); // statut CLOTUREE
            Tx.points(x, a.getCitoyen().getIdUtilisateur(), a.getObjet().getPoids());
            return null;
        });
    }
}
