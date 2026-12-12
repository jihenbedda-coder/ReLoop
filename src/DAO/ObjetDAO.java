package DAO;

import Models.EtatObjet;
import Models.Objet;
import Utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class ObjetDAO {

	public int inserer(Objet o) throws SQLException {
        String sql = "INSERT INTO objets (nom, description, etat, poids, localisation, date_ajout, disponible, type_objet) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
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
            ps.setString(8, o.getClass().getSimpleName());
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
        int id = rs.getInt("id_objet");
        String nom = rs.getString("nom");
        String description = rs.getString("description");
        EtatObjet etat = EtatObjet.valueOf(rs.getString("etat"));
        double poids = rs.getDouble("poids");
        String localisation = rs.getString("localisation");
        LocalDate dateAjout = LocalDate.parse(rs.getString("date_ajout"));
        boolean disponible = rs.getInt("disponible") == 1;
        String typeObjet = rs.getString("type_objet");

        // Si vous avez des sous-classes (ex. Meuble, Vetement), ajoutez-les ici dans le switch
        return switch (typeObjet != null ? typeObjet : "Objet") {
            default -> new Objet(id, nom, description, etat, poids, localisation, dateAjout, disponible);
        };
    }
}