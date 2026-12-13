package DAO;

import Models.EtatObjet;
import Models.Objet;
import Utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;




public class ObjetDAO {

    public int inserer(Objet o) throws SQLException {
        String sql = "INSERT INTO objets (nom, description, categorie, etat, poids, longueur, largeur, hauteur, disponible) VALUES (?,?,?,?,?,?,?,?,?)";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            Models.Dimensions d = o instanceof Models.Meuble m ? m.getDimensions() : null;
            Object[] v = { o.getNom(), o.getDescription(), o.getClass().getSimpleName(), o.getEtat().name(), o.getPoids(),
                    d == null ? null : d.longueur(), d == null ? null : d.largeur(), d == null ? null : d.hauteur(),
                    o.isDisponible() ? 1 : 0 };
            for (int i = 0; i < v.length; i++) ps.setObject(i + 1, v[i]);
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
        // localisation et date d'ajout ne sont pas stockées dans la base
        return new Objet(rs.getInt("id_objet"), rs.getString("nom"), rs.getString("description"),
                EtatObjet.valueOf(rs.getString("etat")), rs.getDouble("poids"), null, null,
                rs.getInt("disponible") == 1);
    }
  }