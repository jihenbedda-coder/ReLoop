package DAO;

import Models.*;
import Utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class ObjetDAO {

    public int inserer(Objet o) throws SQLException {
        String sql = "INSERT INTO objets (nom, description, etat, poids, disponible, localisation, date_ajout, type_objet, "
                   + "taille, couleur, matiere, type_vetement, "
                   + "materiau, longueur, largeur, hauteur, demontable, "
                   + "marque, modele, type_equipement, fonctionnel, presence_batterie) "
                   + "VALUES (?,?,?,?,?,?,?,?, ?,?,?,?, ?,?,?,?,?, ?,?,?,?,?)";
        Connection conn = DatabaseConnection.getConnection();

        // caractéristiques propres à la catégorie (null pour les autres)
        Object[] x = new Object[14];
        if (o instanceof Vetement v) {
            x[0] = v.getTaille(); x[1] = v.getCouleur(); x[2] = v.getMatiere(); x[3] = v.getTypeVetement();
        } else if (o instanceof Meuble m) {
            x[4] = m.getMateriau();
            if (m.getDimensions() != null) {
                x[5] = m.getDimensions().longueur();
                x[6] = m.getDimensions().largeur();
                x[7] = m.getDimensions().hauteur();
            }
            x[8] = m.isDemontable() ? 1 : 0;
        } else if (o instanceof EquipementElectronique e) {
            x[9] = e.getMarque(); x[10] = e.getModele(); x[11] = e.getTypeEquipement();
            x[12] = e.isFonctionnel() ? 1 : 0;
            x[13] = e.isPresenceBatterie() ? 1 : 0;
        }

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.getNom());
            ps.setString(2, o.getDescription());
            ps.setString(3, o.getEtat().name());
            ps.setDouble(4, o.getPoids());
            ps.setInt(5, o.isDisponible() ? 1 : 0);
            ps.setString(6, o.getLocalisation());
            ps.setString(7, o.getDateAjout() != null ? o.getDateAjout().toString() : LocalDate.now().toString());
            ps.setString(8, o.getClass().getSimpleName());
            for (int i = 0; i < x.length; i++) ps.setObject(9 + i, x[i]);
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

    /** Reconstruit la bonne sous-classe (Vetement, Meuble, EquipementElectronique) selon type_objet. */
    private Objet construireObjet(ResultSet rs) throws SQLException {
        String d = rs.getString("date_ajout");
        LocalDate date = d == null ? null : LocalDate.parse(d);
        int id = rs.getInt("id_objet");
        String nom = rs.getString("nom");
        String desc = rs.getString("description");
        EtatObjet etat = EtatObjet.valueOf(rs.getString("etat"));
        double poids = rs.getDouble("poids");
        String lieu = rs.getString("localisation");
        boolean dispo = rs.getInt("disponible") == 1;

        String type = rs.getString("type_objet");
        if (type == null) type = "Objet";

        switch (type) {
            case "Vetement":
                return new Vetement(id, nom, desc, etat, poids, lieu, date, dispo,
                        rs.getString("taille"), rs.getString("couleur"),
                        rs.getString("matiere"), rs.getString("type_vetement"));
            case "Meuble": {
                double lg = rs.getDouble("longueur"), la = rs.getDouble("largeur"), h = rs.getDouble("hauteur");
                Dimensions dim = (lg > 0 && la > 0 && h > 0) ? new Dimensions(lg, la, h) : null;
                return new Meuble(id, nom, desc, etat, poids, lieu, date, dispo,
                        rs.getString("materiau"), dim, rs.getInt("demontable") == 1);
            }
            case "EquipementElectronique":
                return new EquipementElectronique(id, nom, desc, etat, poids, lieu, date, dispo,
                        rs.getString("marque"), rs.getString("modele"), rs.getString("type_equipement"),
                        rs.getInt("fonctionnel") == 1, rs.getInt("presence_batterie") == 1);
            default:
                return new Objet(id, nom, desc, etat, poids, lieu, date, dispo);
        }
    }
}