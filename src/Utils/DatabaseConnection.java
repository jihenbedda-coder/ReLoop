package Utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL ="jdbc:sqlite:C:/Users/Ela/Downloads/reloop_sqlite1/reloop.db";
    private static Connection connection;

    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL);
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON;");
            }
            System.out.println(">>> BD utilisée : " + URL);
            creerTables();
        }
        return connection;
    }

    private static void creerTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS adresses (id_adresse INTEGER PRIMARY KEY AUTOINCREMENT, rue TEXT, ville TEXT, code_postal TEXT, pays TEXT)");
            stmt.execute("CREATE TABLE IF NOT EXISTS utilisateurs (id_utilisateur INTEGER PRIMARY KEY AUTOINCREMENT, nom TEXT NOT NULL, prenom TEXT, email TEXT UNIQUE NOT NULL, mot_de_passe_hash TEXT NOT NULL, telephone TEXT, id_adresse INTEGER, compte_bloque INTEGER NOT NULL DEFAULT 0, role TEXT NOT NULL)");
            stmt.execute("CREATE TABLE IF NOT EXISTS citoyens (id_utilisateur INTEGER PRIMARY KEY, eco_points INTEGER NOT NULL DEFAULT 0)");
            stmt.execute("CREATE TABLE IF NOT EXISTS partenaires (id_utilisateur INTEGER PRIMARY KEY, nom_organisation TEXT NOT NULL, id_adresse_org INTEGER, domaine_activite TEXT)");
            stmt.execute("CREATE TABLE IF NOT EXISTS associations (id_utilisateur INTEGER PRIMARY KEY, domaine_social TEXT, nombre_beneficiaires INTEGER DEFAULT 0)");
            stmt.execute("CREATE TABLE IF NOT EXISTS centres_recyclage (id_utilisateur INTEGER PRIMARY KEY, capacite_traitement REAL, horaires TEXT)");
            stmt.execute("CREATE TABLE IF NOT EXISTS eco_points (id INTEGER PRIMARY KEY AUTOINCREMENT, id_citoyen INTEGER NOT NULL, nombre_points INTEGER NOT NULL, date_attribution TEXT NOT NULL)");
        }
    }
}
