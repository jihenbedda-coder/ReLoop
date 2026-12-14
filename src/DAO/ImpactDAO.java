package DAO;

import Models.Impact;
import Utils.DatabaseConnection;

import java.sql.*;

/**
 * Calcule l'impact à partir des actions terminées : dons acceptés,
 * demandes acceptées (réutilisation) et traitements recyclés.
 */
public class ImpactDAO {

    private static final String SQL = """
            SELECT o.poids, x.reutilise
            FROM (
                SELECT id_objet, id_citoyen, id_association AS id_partenaire, 1 AS reutilise
                FROM dons
              UNION
                SELECT a.id_objet, a.id_citoyen, NULL, 1
                FROM annonces a JOIN demandes d ON d.id_annonce = a.id_annonce
                WHERE d.statut = 'ACCEPTEE'
              UNION
                SELECT t.id_objet, a.id_citoyen, t.id_centre, 0
                FROM traitements t LEFT JOIN annonces a ON a.id_objet = t.id_objet
                WHERE t.statut = 'RECYCLE'
            ) x
            JOIN objets o ON o.id_objet = x.id_objet
            WHERE ? = 0 OR x.id_citoyen = ? OR x.id_partenaire = ?
            """;

    /** Impact de toute la plateforme. */
    public Impact global() throws SQLException {
        return calculer(0);
    }

    /** Impact d'un citoyen, d'une association ou d'un centre de recyclage. */
    public Impact parUtilisateur(int idUtilisateur) throws SQLException {
        return calculer(idUtilisateur);
    }

    private Impact calculer(int id) throws SQLException {
        Impact impact = new Impact();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(SQL)) {
            for (int i = 1; i <= 3; i++) ps.setInt(i, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) impact.ajouter(rs.getDouble("poids"), rs.getInt("reutilise") == 1);
            }
        }
        return impact;
    }
}
