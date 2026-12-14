package DAO;

import Models.*;
import Utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class CollecteDAO {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    public int inserer(Collecte c, int idAssociation) throws SQLException {
        String sql = "INSERT INTO collectes (titre, description, date_collecte, lieu, objets_recherches, statut, id_association) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getTitre());
            ps.setString(2, c.getDescription());
            ps.setString(3, c.getDateCollecte().toString());
            ps.setString(4, c.getLieu());
            ps.setString(5, c.getObjetsRecherches());
            ps.setString(6, c.isOuverte() ? "OUVERTE" : "CLOTUREE");
            ps.setInt(7, idAssociation);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public Collecte trouverParId(int idCollecte) throws SQLException {
        ArrayList<Collecte> res = lister("SELECT * FROM collectes WHERE id_collecte = ?", idCollecte);
        return res.isEmpty() ? null : res.get(0);
    }

    public ArrayList<Collecte> listerOuvertes() throws SQLException {
        return lister("SELECT * FROM collectes WHERE statut = 'OUVERTE' ORDER BY date_collecte");
    }

    public ArrayList<Collecte> listerParAssociation(int idAssociation) throws SQLException {
        return lister("SELECT * FROM collectes WHERE id_association = ? ORDER BY date_collecte DESC", idAssociation);
    }

    public void cloturer(int idCollecte) throws SQLException {
        String sql = "UPDATE collectes SET statut = 'CLOTUREE' WHERE id_collecte = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCollecte);
            ps.executeUpdate();
        }
    }

    private ArrayList<Collecte> lister(String sql, Object... params) throws SQLException {
        ArrayList<Collecte> liste = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(construireCollecte(rs));
                }
            }
        }
        return liste;
    }

    private Collecte construireCollecte(ResultSet rs) throws SQLException {
        Collecte c = new Collecte(
            rs.getInt("id_collecte"),
            rs.getString("titre"),
            rs.getString("description"),
            LocalDate.parse(rs.getString("date_collecte")),
            rs.getString("lieu"),
            rs.getString("objets_recherches"),
            "OUVERTE".equals(rs.getString("statut"))
        );
        Utilisateur u = utilisateurDAO.trouverParId(rs.getInt("id_association"));
        if (u instanceof Association a) c.setAssociation(a);
        return c;
    }
}