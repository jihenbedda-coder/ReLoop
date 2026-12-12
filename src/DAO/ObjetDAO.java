package DAO;

import Models.EtatObjet;
import Models.Objet;
import Utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;

public class ObjetDAO {

	public int inserer(Objet o) throws SQLException {
        String sql = "INSERT INTO objets (nom, description, etat, poids, localisation, date_ajout, disponible) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.getNom());
            ps.setString(2, o.getDescription());
            ps.setString(3, o.getEtat().name());
            ps.setDouble(4, o.getPoids());
            ps.setString(5, o.getLocalisation());
            LocalDate date = (o.getDateAjout() != null) ? o.getDateAjout() : LocalDate.now();
            ps.setString(6, date.toString());
            ps.setInt(7, o.isDisponible() ? 1 : 0);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public Objet trouverParId(int idObjet) throws SQLException {
        String sql = "SELECT * FROM objets WHERE id_objet = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idObjet);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Objet(
                        rs.getInt("id_objet"),
                        rs.getString("nom"),
                        rs.getString("description"),
                        EtatObjet.valueOf(rs.getString("etat")),
                        rs.getDouble("poids"),
                        rs.getString("localisation"),
                        LocalDate.parse(rs.getString("date_ajout")),
                        rs.getInt("disponible") == 1
                    );
                }
            }
        }
        return null;
    }

    public void mettreAJourDisponibilite(int idObjet, boolean disponible) throws SQLException {
        String sql = "UPDATE objets SET disponible = ? WHERE id_objet = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, disponible ? 1 : 0);
            ps.setInt(2, idObjet);
            ps.executeUpdate();
        }
    }
}