package Services;
import Models.*;
import java.sql.*;

/** Dons aux associations et traitements des centres de recyclage. */
public class PartenaireService {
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

    public void accepterObjet(CentreRecyclage centre, Objet o) throws Exception {
        if (o.getEtat() != EtatObjet.MAUVAIS) throw new IllegalArgumentException("Objet encore réutilisable.");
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
            Tx.update(c, "INSERT INTO traitements (id_objet,id_centre,quantite_kg,statut,date_traitement) VALUES (?,?,?,'ACCEPTE',date('now'))",
                    o.getIdObjet(), centre.getIdUtilisateur(), o.getPoids());
            return null;
        });
    }

    public void recycler(CentreRecyclage centre, Objet o) throws Exception {
        Tx.run(c -> {
            if (Tx.update(c, "UPDATE traitements SET statut='RECYCLE' WHERE id_objet=? AND id_centre=? AND statut='ACCEPTE'",
                    o.getIdObjet(), centre.getIdUtilisateur()) == 0)
                throw new IllegalStateException("L'objet doit d'abord être accepté.");
            return null;
        });
    }
}
