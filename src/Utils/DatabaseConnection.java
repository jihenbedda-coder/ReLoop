package Utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL ="jdbc:sqlite:reloop.db";
    private static Connection connection;

    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL);
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON;");
                migrer(stmt);
            }
            System.out.println(">>> BD utilisée : " + URL);

        }
        return connection;
    }

    /** Met à jour automatiquement une ancienne base (peut être relancé sans risque). */
    private static void migrer(Statement st) throws SQLException {
        // 1. table des collectes organisées par les associations
        st.executeUpdate("CREATE TABLE IF NOT EXISTS collectes ("
                + "id_collecte INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "titre TEXT NOT NULL, "
                + "description TEXT, "
                + "date_collecte TEXT NOT NULL, "
                + "lieu TEXT NOT NULL, "
                + "objets_recherches TEXT, "
                + "statut TEXT NOT NULL DEFAULT 'OUVERTE', "
                + "id_association INTEGER NOT NULL, "
                + "FOREIGN KEY (id_association) REFERENCES utilisateurs(id_utilisateur) ON DELETE CASCADE)");

        // 2. un don peut être destiné à une collecte
        try {
            st.executeUpdate("ALTER TABLE annonces ADD COLUMN id_collecte INTEGER");
        } catch (SQLException dejaFait) { /* la colonne existe déjà */ }

        // 3. anciens types d'offre supprimés (VENTE, ECHANGE) -> DON
        st.executeUpdate("UPDATE annonces SET type_offre = 'DON' WHERE type_offre IN ('VENTE','ECHANGE')");

        // 4. les annonces de recyclage n'attendent plus la modération
        st.executeUpdate("UPDATE annonces SET statut = 'ACTIVE' WHERE type_offre = 'RECYCLAGE' AND statut = 'EN_ATTENTE'");
    }


}