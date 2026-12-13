package DAO;
import Models.*;
import Utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class UtilisateurDAO {
	
	private final AdresseDAO adresseDAO = new AdresseDAO();

    public int inserer(Utilisateur u) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        int idAdresse = adresseDAO.inserer(u.getAdresse());
        String role = determinerRole(u);

        String sqlUser = "INSERT INTO utilisateurs (nom, prenom, email, mot_de_passe_hash, telephone, id_adresse, compte_bloque, role) "
                       + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        int idGenere = -1;

        try (PreparedStatement ps = conn.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getMotDePasse()); // Adaptez le getter si nommé getMotDePasse()
            ps.setString(5, u.getTelephone());
            if (idAdresse != -1) ps.setInt(6, idAdresse);
            else ps.setNull(6, Types.INTEGER);
            ps.setInt(7, u.isCompteBloque() ? 1 : 0);
            ps.setString(8, role);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    idGenere = rs.getInt(1);
                }
            }
        }

        if (idGenere == -1) return -1;

        // Insertion dans la table fille correspondante
        if (u instanceof Citoyen c) {
            String sql = "INSERT INTO citoyens (id_utilisateur, eco_points) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idGenere);
                ps.setInt(2, c.getEcoPoints());
                ps.executeUpdate();
            }
        } else if (u instanceof Partenaire p) {
            int idAdresseOrg = adresseDAO.inserer(p.getAdresseOrganisation());
            String sqlPart = "INSERT INTO partenaires (id_utilisateur, nom_organisation, id_adresse_org, domaine_activite) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlPart)) {
                ps.setInt(1, idGenere);
                ps.setString(2, p.getNomOrganisation());
                if (idAdresseOrg != -1) ps.setInt(3, idAdresseOrg);
                else ps.setNull(3, Types.INTEGER);
                ps.setString(4, p.getDomaineActivite());
                ps.executeUpdate();
            }

            if (p instanceof Association a) {
                String sqlAssoc = "INSERT INTO associations (id_utilisateur, domaine_social, nombre_beneficiaires) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlAssoc)) {
                    ps.setInt(1, idGenere);
                    ps.setString(2, a.getDomaineSocial());
                    ps.setInt(3, a.getNombreBeneficiaires());
                    ps.executeUpdate();
                }
            } else if (p instanceof CentreRecyclage cr) {
                String sqlCentre = "INSERT INTO centres_recyclage (id_utilisateur, capacite_traitement, horaires) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlCentre)) {
                    ps.setInt(1, idGenere);
                    ps.setDouble(2, cr.getCapaciteTraitement());
                    ps.setString(3, cr.getHoraires());
                    ps.executeUpdate();
                }
            }
        }

        return idGenere;
    }

    public Utilisateur trouverParEmail(String email) throws SQLException {
        String sql = "SELECT * FROM utilisateurs WHERE email = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construireUtilisateur(rs);
                }
            }
        }
        return null;
    }

    public Utilisateur trouverParId(int idUtilisateur) throws SQLException {
        String sql = "SELECT * FROM utilisateurs WHERE id_utilisateur = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construireUtilisateur(rs);
                }
            }
        }
        return null;
    }

    public ArrayList<Utilisateur> listerTous() throws SQLException {
        ArrayList<Utilisateur> liste = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs";
        Connection conn = DatabaseConnection.getConnection();

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(construireUtilisateur(rs));
            }
        }
        return liste;
    }

    public void changerStatutBlocage(int idUtilisateur, boolean bloque) throws SQLException {
        String sql = "UPDATE utilisateurs SET compte_bloque = ? WHERE id_utilisateur = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bloque ? 1 : 0);
            ps.setInt(2, idUtilisateur);
            ps.executeUpdate();
        }
    }

    public void ajouterEcoPoints(int idCitoyen, int points) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();

        String sqlHist = "INSERT INTO eco_points (id_citoyen, nombre_points, date_attribution) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlHist)) {
            ps.setInt(1, idCitoyen);
            ps.setInt(2, points);
            ps.setString(3, LocalDate.now().toString());
            ps.executeUpdate();
        }

        String sqlUpdate = "UPDATE citoyens SET eco_points = eco_points + ? WHERE id_utilisateur = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
            ps.setInt(1, points);
            ps.setInt(2, idCitoyen);
            ps.executeUpdate();
        }
    }

    private Utilisateur construireUtilisateur(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_utilisateur");
        String nom = rs.getString("nom");
        String prenom = rs.getString("prenom");
        String email = rs.getString("email");
        String hash = rs.getString("mot_de_passe_hash");
        String tel = rs.getString("telephone");
        int idAddr = rs.getInt("id_adresse");
        Adresse adresse = rs.wasNull() ? null : adresseDAO.trouverParId(idAddr);
        boolean bloque = rs.getInt("compte_bloque") == 1;
        String role = rs.getString("role");

        Connection conn = DatabaseConnection.getConnection();

        switch (role) {
            case "ADMIN":
                return new Administrateur(id, nom, prenom, email, hash, tel, adresse, bloque);

            case "CITOYEN":
                int ecoPoints = 0;
                try (PreparedStatement ps = conn.prepareStatement("SELECT eco_points FROM citoyens WHERE id_utilisateur = ?")) {
                    ps.setInt(1, id);
                    try (ResultSet r2 = ps.executeQuery()) {
                        if (r2.next()) ecoPoints = r2.getInt("eco_points");
                    }
                }
                return new Citoyen(id, nom, prenom, email, hash, tel, adresse, bloque, ecoPoints);

            case "ASSOCIATION":
                String sqlA = "SELECT p.nom_organisation, p.id_adresse_org, p.domaine_activite, a.domaine_social, a.nombre_beneficiaires "
                            + "FROM partenaires p JOIN associations a ON p.id_utilisateur = a.id_utilisateur WHERE p.id_utilisateur = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlA)) {
                    ps.setInt(1, id);
                    try (ResultSet r2 = ps.executeQuery()) {
                        if (r2.next()) {
                            int idAddrOrg = r2.getInt("id_adresse_org");
                            Adresse addrOrg = r2.wasNull() ? null : adresseDAO.trouverParId(idAddrOrg);
                            return new Association(id, nom, prenom, email, hash, tel, adresse, bloque,
                                    r2.getString("nom_organisation"), addrOrg, r2.getString("domaine_activite"),
                                    r2.getString("domaine_social"), r2.getInt("nombre_beneficiaires"));
                        }
                    }
                }
                break;

            case "CENTRE_RECYCLAGE":
                String sqlC = "SELECT p.nom_organisation, p.id_adresse_org, p.domaine_activite, c.capacite_traitement, c.horaires "
                            + "FROM partenaires p JOIN centres_recyclage c ON p.id_utilisateur = c.id_utilisateur WHERE p.id_utilisateur = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlC)) {
                    ps.setInt(1, id);
                    try (ResultSet r2 = ps.executeQuery()) {
                        if (r2.next()) {
                            int idAddrOrg = r2.getInt("id_adresse_org");
                            Adresse addrOrg = r2.wasNull() ? null : adresseDAO.trouverParId(idAddrOrg);
                            return new CentreRecyclage(id, nom, prenom, email, hash, tel, adresse, bloque,
                                    r2.getString("nom_organisation"), addrOrg, r2.getString("domaine_activite"),
                                    r2.getDouble("capacite_traitement"), r2.getString("horaires"));
                        }
                    }
                }
                break;
        }
        return null;
    }

    private String determinerRole(Utilisateur u) {
        if (u instanceof Administrateur) return "ADMIN";
        if (u instanceof Association) return "ASSOCIATION";
        if (u instanceof CentreRecyclage) return "CENTRE_RECYCLAGE";
        return "CITOYEN";
    }
}
