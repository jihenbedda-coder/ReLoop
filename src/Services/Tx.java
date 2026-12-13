package Services;
import Utils.DatabaseConnection;
import java.sql.*;

/** Exécute plusieurs écritures dans une seule transaction. */
final class Tx {
    interface Action<T> { T run(Connection c) throws Exception; }

    static <T> T run(Action<T> a) throws Exception {
        Connection c = DatabaseConnection.getConnection();
        c.setAutoCommit(false);
        try {
            T r = a.run(c);
            c.commit();
            return r;
        } catch (Exception e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(true);
        }
    }

    static int update(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
            return ps.executeUpdate();
        }
    }

    static void points(Connection c, int idCitoyen, double poids) throws SQLException {
        int pts = (int) (poids * 5); // 5 points par kg
        update(c, "INSERT INTO eco_points (id_citoyen, nombre_points, date_attribution) VALUES (?,?,date('now'))", idCitoyen, pts);
        update(c, "UPDATE citoyens SET eco_points = eco_points + ? WHERE id_utilisateur = ?", pts, idCitoyen);
    }

    /** Réserve l'objet ; échoue s'il est déjà pris. */
    static void reserver(Connection c, int idObjet) throws SQLException {
        if (update(c, "UPDATE objets SET disponible = 0 WHERE id_objet = ? AND disponible = 1", idObjet) == 0)
            throw new IllegalStateException("Objet indisponible.");
    }
}
