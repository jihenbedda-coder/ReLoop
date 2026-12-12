package DAO;

import Models.*;
import Utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class DemandeDAO {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final AnnonceDAO annonceDAO = new AnnonceDAO();

    public int inserer(Demande d, int idCitoyen, Integer idPartenaire, int idAnnonce) throws SQLException {
        String sql = "INSERT INTO demandes (date_demande, message, statut, type_demande, id_citoyen, id_partenaire, id_annonce) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            LocalDate date = (d.getDateDemande() != null) ? d.getDateDemande() : LocalDate.now();
            ps.setString(1, date.toString());
            ps.setString(2, d.getMessage());
            ps.setString(3, d.consulterStatut().name());
            ps.setString(4, d.getTypeDemande().name());
            ps.setInt(5, idCitoyen);
            if (idPartenaire != null) ps.setInt(6, idPartenaire);
            else ps.setNull(6, Types.INTEGER);
            ps.setInt(7, idAnnonce);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public ArrayList<Demande> listerParAnnonce(int idAnnonce) throws SQLException {
        ArrayList<Demande> liste = new ArrayList<>();
        String sql = "SELECT * FROM demandes WHERE id_annonce = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAnnonce);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(construireDemande(rs));
                }
            }
        }
        return liste;
    }

    public ArrayList<Demande> listerParCitoyen(int idCitoyen) throws SQLException {
        ArrayList<Demande> liste = new ArrayList<>();
        String sql = "SELECT * FROM demandes WHERE id_citoyen = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCitoyen);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(construireDemande(rs));
                }
            }
        }
        return liste;
    }

    public void changerStatut(int idDemande, StatutDemande statut) throws SQLException {
        String sql = "UPDATE demandes SET statut = ? WHERE id_demande = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            ps.setInt(2, idDemande);
            ps.executeUpdate();
        }
    }

    private Demande construireDemande(ResultSet rs) throws SQLException {
        Demande d = new Demande(
            rs.getInt("id_demande"),
            LocalDate.parse(rs.getString("date_demande")),
            rs.getString("message"),
            StatutDemande.valueOf(rs.getString("statut")),
            TypeDemande.valueOf(rs.getString("type_demande"))
        );

        Utilisateur u = utilisateurDAO.trouverParId(rs.getInt("id_citoyen"));
        if (u instanceof Citoyen c) d.setCitoyen(c);

        int idPart = rs.getInt("id_partenaire");
        if (!rs.wasNull()) {
            Utilisateur p = utilisateurDAO.trouverParId(idPart);
            if (p instanceof Partenaire part) d.setPartenaire(part);
        }

        d.setAnnonce(annonceDAO.trouverParId(rs.getInt("id_annonce")));
        return d;
    }
}
