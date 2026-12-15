package Services;
import DAO.AnnonceDAO;
import Models.*;
import java.sql.*;

/** Dons aux associations et traitements des centres de recyclage. */
public class PartenaireService {
    private final AnnonceDAO annonces = new AnnonceDAO();

    /** L'association accepte le don d'une annonce : vérifie l'état, réserve l'objet, clôture l'annonce, points au donateur. */
    public void recevoirDon(Association a, Annonce n) throws Exception {
        Annonce fraiche = annonces.trouverParId(n.getIdAnnonce());
        if (fraiche == null || fraiche.consulterStatut() != StatutAnnonce.ACTIVE)
            throw new IllegalStateException("Cette annonce n'est plus disponible (supprimée par le citoyen).");
        Objet o = n.getObjet();
        if (!a.verifierObjet(o)) throw new IllegalArgumentException("Objet non acceptable en don (état insuffisant).");
        int idDonateur = n.getCitoyen().getIdUtilisateur();
        Tx.run(c -> {
            Tx.reserver(c, o.getIdObjet());
            Tx.update(c, "INSERT INTO dons (date_reception,id_objet,id_association,id_citoyen) VALUES (date('now'),?,?,?)",
                    o.getIdObjet(), a.getIdUtilisateur(), idDonateur);
            Tx.points(c, idDonateur, o.getPoids());
            annonces.supprimer(n.getIdAnnonce()); // statut CLOTUREE
            return null;
        });
    }

    /** L'association refuse le don : l'annonce passe à REFUSEE. */
    public void refuserDon(Association a, Annonce n) throws Exception {
        annonces.moderer(n.getIdAnnonce(), StatutAnnonce.REFUSEE, a.getIdUtilisateur());
    }

    /** Don direct (sans annonce). */
    public void recevoirDon(Association a, Objet o, Integer idDonateur) throws Exception {
        if (!a.verifierObjet(o)) throw new IllegalArgumentException("Objet non acceptable en don.");
        Tx.run(c -> {
            Tx.reserver(c, o.getIdObjet());
            Tx.update(c, "INSERT INTO dons (date_reception,id_objet,id_association,id_citoyen) VALUES (date('now'),?,?,?)",
                    o.getIdObjet(), a.getIdUtilisateur(), idDonateur);
            if (idDonateur != null) Tx.points(c, idDonateur, o.getPoids());
            return null;
        });
    }

    /** Le centre accepte une annonce de recyclage : l'objet est recyclé tout de suite et l'annonce est clôturée. */
    public void accepterRecyclage(CentreRecyclage centre, Annonce n) throws Exception {
        Annonce fraiche = annonces.trouverParId(n.getIdAnnonce());
        if (fraiche == null || fraiche.consulterStatut() != StatutAnnonce.ACTIVE)
            throw new IllegalStateException("Cette annonce n'est plus disponible (supprimée par le citoyen).");
        Objet o = fraiche.getObjet();
        // règle métier du modèle : seul un objet non réutilisable est recyclable
        if (!centre.verifierObjet(o))
            throw new IllegalArgumentException("Objet encore réutilisable : il ne peut pas être recyclé.");
        Tx.run(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COALESCE(SUM(quantite_kg),0) FROM traitements WHERE id_centre=? AND statut<>'RECYCLE'")) {
                ps.setInt(1, centre.getIdUtilisateur());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getDouble(1) + o.getPoids() > centre.getCapaciteTraitement())
                        throw new IllegalStateException("Capacité dépassée.");
                }
            }
            Tx.reserver(c, o.getIdObjet());
            // accepté = recyclé directement
            Tx.update(c, "INSERT INTO traitements (id_objet,id_centre,quantite_kg,statut,date_traitement) VALUES (?,?,?,'RECYCLE',date('now'))",
                    o.getIdObjet(), centre.getIdUtilisateur(), o.getPoids());
            Tx.update(c, "UPDATE annonces SET statut='CLOTUREE' WHERE id_annonce=?", fraiche.getIdAnnonce());
            return null;
        });
    }

    /** Le centre refuse l'annonce de recyclage : elle passe à REFUSEE. */
    public void refuserRecyclage(CentreRecyclage centre, Annonce n) throws Exception {
        Annonce fraiche = annonces.trouverParId(n.getIdAnnonce());
        if (fraiche == null || fraiche.consulterStatut() != StatutAnnonce.ACTIVE)
            throw new IllegalStateException("Cette annonce n'est plus disponible (supprimée par le citoyen).");
        annonces.moderer(n.getIdAnnonce(), StatutAnnonce.REFUSEE, centre.getIdUtilisateur());
    }
}