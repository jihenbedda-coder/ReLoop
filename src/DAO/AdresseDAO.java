package DAO;
import Models.Adresse;
import Utils.DatabaseConnection;

import java.sql.*;
public class AdresseDAO {
	public int inserer(Adresse adresse) throws SQLException {
        if (adresse == null) return -1;

        String sql = "INSERT INTO adresses (rue, code_postal, ville, pays) VALUES (?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, adresse.getRue());
            ps.setString(2, adresse.getCodePostal());
            ps.setString(3, adresse.getVille());
            ps.setString(4, adresse.getPays());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public Adresse trouverParId(int idAdresse) throws SQLException {
        String sql = "SELECT * FROM adresses WHERE id_adresse = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAdresse);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Adresse(
                        rs.getString("rue"),
                        rs.getString("code_postal"),
                        rs.getString("ville"),
                        rs.getString("pays")
                    );
                }
            }
        }
        return null;
    }

}
