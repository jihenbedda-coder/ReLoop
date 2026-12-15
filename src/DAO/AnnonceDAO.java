package DAO;

import Models.*;
import Utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class AnnonceDAO {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final ObjetDAO objetDAO = new ObjetDAO();

    public int inserer(Annonce a, int idCitoyen, int idObjet) throws SQLException {
        String sql = "INSERT INTO annonces (titre, description, date_publication, type_offre, statut, id_citoyen, id_objet, id_collecte) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getTitre());
            ps.setString(2, a.getDescription());
            LocalDate date = (a.getDatePublication() != null) ? a.getDatePublication() : LocalDate.now();
            ps.setString(3, date.toString());
            ps.setString(4, a.getTypeOffre().name());
            ps.setString(5, a.consulterStatut().name());
            ps.setInt(6, idCitoyen);
            ps.setInt(7, idObjet);
            if (a.getIdCollecte() != null) ps.setInt(8, a.getIdCollecte());
            else ps.setNull(8, Types.INTEGER);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public ArrayList<Annonce> listerParStatut(StatutAnnonce statut) throws SQLException {
        ArrayList<Annonce> liste = new ArrayList<>();
        String sql = "SELECT * FROM annonces WHERE statut = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(construireAnnonce(rs));
                }
            }
        }
        return liste;
    }

    public ArrayList<Annonce> listerParCitoyen(int idCitoyen) throws SQLException {
        ArrayList<Annonce> liste = new ArrayList<>();
        String sql = "SELECT * FROM annonces WHERE id_citoyen = ? ORDER BY id_annonce DESC";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCitoyen);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(construireAnnonce(rs));
            }
        }
        return liste;
    }

    /** Annonces d'un type déjà traitées par un partenaire (acceptées ou refusées par lui). */
    public ArrayList<Annonce> listerTraiteesPar(int idPartenaire, TypeOffre type) throws SQLException {
        ArrayList<Annonce> liste = new ArrayList<>();
        String sql = "SELECT * FROM annonces WHERE type_offre = ? AND ("
                   + "id_moderateur = ? "
                   + "OR id_objet IN (SELECT id_objet FROM dons WHERE id_association = ?) "
                   + "OR id_objet IN (SELECT id_objet FROM traitements WHERE id_centre = ?)) "
                   + "ORDER BY id_annonce DESC";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type.name());
            ps.setInt(2, idPartenaire);
            ps.setInt(3, idPartenaire);
            ps.setInt(4, idPartenaire);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(construireAnnonce(rs));
            }
        }
        return liste;
    }

    public ArrayList<Annonce> listerAnnoncesActives() throws SQLException {
        return listerParStatut(StatutAnnonce.ACTIVE);
    }

    public Annonce trouverParId(int idAnnonce) throws SQLException {
        String sql = "SELECT * FROM annonces WHERE id_annonce = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAnnonce);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construireAnnonce(rs);
                }
            }
        }
        return null;
    }

    public void moderer(int idAnnonce, StatutAnnonce nouveauStatut, int idModerateur) throws SQLException {
        String sql = "UPDATE annonces SET statut = ?, id_moderateur = ? WHERE id_annonce = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nouveauStatut.name());
            ps.setInt(2, idModerateur);
            ps.setInt(3, idAnnonce);
            ps.executeUpdate();
        }
    }

    public void supprimer(int idAnnonce) throws SQLException {
        String sql = "UPDATE annonces SET statut = ? WHERE id_annonce = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, StatutAnnonce.CLOTUREE.name());
            ps.setInt(2, idAnnonce);
            ps.executeUpdate();
        }
    }

    private Annonce construireAnnonce(ResultSet rs) throws SQLException {
        Objet objet = objetDAO.trouverParId(rs.getInt("id_objet"));
        Annonce a = new Annonce(
            rs.getInt("id_annonce"),
            rs.getString("titre"),
            rs.getString("description"),
            LocalDate.parse(rs.getString("date_publication")),
            TypeOffre.valueOf(rs.getString("type_offre")),
            StatutAnnonce.valueOf(rs.getString("statut")),
            objet
        );

        Utilisateur u = utilisateurDAO.trouverParId(rs.getInt("id_citoyen"));
        if (u instanceof Citoyen c) a.setCitoyen(c);

        int idMod = rs.getInt("id_moderateur");
        if (!rs.wasNull()) {
            Utilisateur m = utilisateurDAO.trouverParId(idMod);
            if (m instanceof Administrateur admin) a.setModerateur(admin);
        }

        int idCol = rs.getInt("id_collecte");
        if (!rs.wasNull()) a.setIdCollecte(idCol);
        return a;
    }
}