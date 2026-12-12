package Utils;
import java.sql.Connection;

public class TestDB {

	public static void main(String[] args) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            System.out.println("Connexion SQLite réussie ! Fichier reloop.db prêt.");
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
