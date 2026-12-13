package Services;
import DAO.*;
import Models.*;
import java.util.List;

public class AnnonceService {
    private final AnnonceDAO annonces = new AnnonceDAO();
    private final ObjetDAO objets = new ObjetDAO();

    public void publier(Citoyen c, String titre, String desc, TypeOffre type, Objet o) throws Exception {
        if (titre.isBlank() || type == null) throw new IllegalArgumentException("Titre et type obligatoires.");
        Tx.run(x -> {
            int idObjet = objets.inserer(o);
            Annonce a = new Annonce(titre, desc, type, o);
            a.publier(); // statut EN_ATTENTE
            return annonces.inserer(a, c.getIdUtilisateur(), idObjet);
        });
    }

    public List<Annonce> actives() throws Exception { return annonces.listerAnnoncesActives(); }
    public List<Annonce> enAttente() throws Exception { return annonces.listerParStatut(StatutAnnonce.EN_ATTENTE); }

    public void moderer(Utilisateur admin, Annonce a, boolean accepter) throws Exception {
        if (!(admin instanceof Administrateur)) throw new SecurityException("Réservé à l'administrateur.");
        if (annonces.trouverParId(a.getIdAnnonce()).consulterStatut() != StatutAnnonce.EN_ATTENTE)
            throw new IllegalStateException("Annonce déjà modérée.");
        annonces.moderer(a.getIdAnnonce(), accepter ? StatutAnnonce.ACTIVE : StatutAnnonce.REFUSEE, admin.getIdUtilisateur());
    }
}
