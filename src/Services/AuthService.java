package Services;
import DAO.UtilisateurDAO;
import Models.*;

public class AuthService {
    private final UtilisateurDAO dao = new UtilisateurDAO();

    public Utilisateur connecter(String email, String mdp) throws Exception {
        Utilisateur u = dao.trouverParEmail(email.trim());
        if (u == null || !u.seConnecter(email.trim(), mdp))
            throw new IllegalArgumentException("Identifiants invalides ou compte bloqué.");
        return u;
    }

    /** Inscrit tout type d'utilisateur (citoyen, association, centre). */
    public int inscrire(Utilisateur u) throws Exception {
        if (u.getNom().isBlank() || u.getPrenom().isBlank() || !u.getEmail().contains("@"))
            throw new IllegalArgumentException("Nom, prénom et email valide obligatoires.");
        if (dao.trouverParEmail(u.getEmail()) != null)
            throw new IllegalArgumentException("Email déjà utilisé.");
        return Tx.run(c -> dao.inserer(u));
    }

    public void bloquer(Utilisateur acteur, int idCible, boolean bloque) throws Exception {
        if (!(acteur instanceof Administrateur)) throw new SecurityException("Réservé à l'administrateur.");
        dao.changerStatutBlocage(idCible, bloque);
    }

    public java.util.List<Utilisateur> lister() throws Exception {
        return dao.listerTous().stream().filter(u -> !(u instanceof Administrateur)).toList();
    }

    public void creerAdminParDefaut() throws Exception {
        if (dao.listerTous().stream().noneMatch(u -> u instanceof Administrateur))
            inscrire(new Administrateur(0, "Admin", "ReLoop", "admin@reloop.tn", "admin123", "", null));
    }
}
