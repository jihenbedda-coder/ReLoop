package DAO;

import Models.EtatObjet;
import Models.Objet;
import Utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;




public class ObjetDAO {

	public int inserer(Objet o) throws SQLException {
	    String sql = "INSERT INTO objets (nom, description, etat, poids, disponible, localisation, date_ajout, type_objet) "
	               + "VALUES (?,?,?,?,?,?,?,?)";
	    Connection conn = DatabaseConnection.getConnection();
	    try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
	        ps.setString(1, o.getNom());
	        ps.setString(2, o.getDescription());
	        ps.setString(3, o.getEtat().name());
	        ps.setDouble(4, o.getPoids());
	        ps.setInt(5, o.isDisponible() ? 1 : 0);
	        ps.setString(6, o.getLocalisation());
	        ps.setString(7, o.getDateAjout() != null ? o.getDateAjout().toString() : LocalDate.now().toString());
	        ps.setString(8, o.getClass().getSimpleName());
	        ps.executeUpdate();
	        try (ResultSet rs = ps.getGeneratedKeys()) {
	            if (rs.next()) return rs.getInt(1);
	        }
	    }
	    throw new SQLException("Objet non inséré.");
	}

    public Objet trouverParId(int idObjet) throws SQLException {
        String sql = "SELECT * FROM objets WHERE id_objet = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idObjet);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construireObjet(rs);
                }
            }
        }
        return null;
    }

    public ArrayList<Objet> listerTous() throws SQLException {
        ArrayList<Objet> liste = new ArrayList<>();
        String sql = "SELECT * FROM objets";
        Connection conn = DatabaseConnection.getConnection();

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(construireObjet(rs));
            }
        }
        return liste;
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

    private Objet construireObjet(ResultSet rs) throws SQLException {
        String d = rs.getString("date_ajout");
        return new Objet(rs.getInt("id_objet"), rs.getString("nom"), rs.getString("description"),
                EtatObjet.valueOf(rs.getString("etat")), rs.getDouble("poids"),
                rs.getString("localisation"),
                d == null ? null : LocalDate.parse(d),
                rs.getInt("disponible") == 1);
    }
  }