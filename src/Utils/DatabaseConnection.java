package Utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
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

        // 5. accepter le statut ANNULEE : si un CHECK sur statut existe, on reconstruit la table
        String ddl = null;
        try (ResultSet rs = st.executeQuery("SELECT sql FROM sqlite_master WHERE type='table' AND name='annonces'")) {
            if (rs.next()) ddl = rs.getString(1);
        }
        if (ddl != null && ddl.toUpperCase().contains("CHECK") && !ddl.contains("ANNULEE")) {
            String nouveau = ddl.replace("'CLOTUREE'", "'CLOTUREE','ANNULEE'")
                                .replace("annonces", "annonces_new");
            st.executeUpdate("PRAGMA foreign_keys = OFF");
            st.executeUpdate(nouveau);
            st.executeUpdate("INSERT INTO annonces_new SELECT * FROM annonces");
            st.executeUpdate("DROP TABLE annonces");
            st.executeUpdate("ALTER TABLE annonces_new RENAME TO annonces");
            st.executeUpdate("PRAGMA foreign_keys = ON");
        }

        // 6. anciens traitements "ACCEPTE" : accepter = recycler directement
        st.executeUpdate("UPDATE traitements SET statut = 'RECYCLE' WHERE statut = 'ACCEPTE'");

        // 7. annonces déjà acceptées (don reçu / objet recyclé) : elles ne restent que dans l'historique
        st.executeUpdate("UPDATE annonces SET statut = 'CLOTUREE' WHERE statut = 'ACTIVE' AND type_offre = 'RECYCLAGE' "
                + "AND id_objet IN (SELECT id_objet FROM traitements)");
        st.executeUpdate("UPDATE annonces SET statut = 'CLOTUREE' WHERE statut = 'ACTIVE' AND type_offre = 'DON' "
                + "AND id_objet IN (SELECT id_objet FROM dons)");

        // 8. caractéristiques propres à chaque catégorie d'objet (vêtement, meuble, équipement électronique)
        String[] colonnes = {
            "taille TEXT", "couleur TEXT", "matiere TEXT", "type_vetement TEXT",
            "materiau TEXT", "longueur REAL", "largeur REAL", "hauteur REAL", "demontable INTEGER",
            "marque TEXT", "modele TEXT", "type_equipement TEXT", "fonctionnel INTEGER", "presence_batterie INTEGER"
        };
        for (String col : colonnes) {
            try {
                st.executeUpdate("ALTER TABLE objets ADD COLUMN " + col);
            } catch (SQLException dejaFait) { /* la colonne existe déjà */ }
        }
    }


}