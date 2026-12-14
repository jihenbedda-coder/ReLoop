package Services;
import DAO.*;
import Models.*;
import java.util.ArrayList;
import java.util.List;

public class AnnonceService {
    private final AnnonceDAO annonces = new AnnonceDAO();
    private final ObjetDAO objets = new ObjetDAO();
    private final CollecteDAO collectes = new CollecteDAO();

    /** Publie l'annonce et renvoie l'identifiant de l'objet créé (sert à enregistrer sa photo). */
    public int publier(Citoyen c, String titre, String desc, TypeOffre type, Objet o) throws Exception {
        return publier(c, titre, desc, type, o, null);
    }

    private int publier(Citoyen c, String titre, String desc, TypeOffre type, Objet o, Integer idCollecte) throws Exception {
        if (titre.isBlank() || type == null) throw new IllegalArgumentException("Titre et type obligatoires.");
        return Tx.run(x -> {
            int idObjet = objets.inserer(o);
            Annonce a = new Annonce(titre, desc, type, o);
            a.publier(); // statut EN_ATTENTE
            a.setIdCollecte(idCollecte);
            // don et recyclage : publiés directement, sans attendre la modération de l'admin
            if (type == TypeOffre.DON || type == TypeOffre.RECYCLAGE) a.setStatut(StatutAnnonce.ACTIVE);
            annonces.inserer(a, c.getIdUtilisateur(), idObjet);
            return idObjet;
        });
    }

    /** Un citoyen envoie un don pour une collecte ouverte (visible seulement par l'association organisatrice). */
    public int donnerPourCollecte(Citoyen c, Collecte col, String desc, Objet o) throws Exception {
        if (col == null) throw new IllegalArgumentException("Choisissez une collecte.");
        Collecte fraiche = collectes.trouverParId(col.getIdCollecte());
        if (fraiche == null || !fraiche.isOuverte()) throw new IllegalStateException("Cette collecte est clôturée.");
        return publier(c, "Don pour : " + col.getTitre(), desc, TypeOffre.DON, o, col.getIdCollecte());
    }

    public List<Annonce> actives() throws Exception { return annonces.listerAnnoncesActives(); }
    public List<Annonce> enAttente() throws Exception { return annonces.listerParStatut(StatutAnnonce.EN_ATTENTE); }

    /** Ce que voient les citoyens : jamais les dons ni le recyclage. */
    public List<Annonce> pourCitoyens() throws Exception {
        return annonces.listerAnnoncesActives().stream()
                .filter(a -> a.getTypeOffre() == TypeOffre.REPARATION
                        || a.getTypeOffre() == TypeOffre.RECUPERATION)
                .toList();
    }

    /** Réservé aux associations : dons libres + dons destinés à SES collectes. */
    public List<Annonce> dons(Association asso) throws Exception {
        List<Annonce> res = new ArrayList<>();
        for (Annonce n : annonces.listerAnnoncesActives()) {
            if (n.getTypeOffre() != TypeOffre.DON || !n.getObjet().isDisponible()) continue;
            Integer idCol = n.getIdCollecte();
            if (idCol != null) {
                Collecte col = collectes.trouverParId(idCol);
                if (col == null || col.getAssociation() == null
                        || col.getAssociation().getIdUtilisateur() != asso.getIdUtilisateur()) continue;
            }
            res.add(n);
        }
        return res;
    }

    /** Réservé au centre de recyclage. */
    public List<Annonce> recyclage() throws Exception {
        return annonces.listerAnnoncesActives().stream()
                .filter(a -> a.getTypeOffre() == TypeOffre.RECYCLAGE)
                .toList();
    }

    public void moderer(Utilisateur admin, Annonce a, boolean accepter) throws Exception {
        if (!(admin instanceof Administrateur)) throw new SecurityException("Réservé à l'administrateur.");
        if (annonces.trouverParId(a.getIdAnnonce()).consulterStatut() != StatutAnnonce.EN_ATTENTE)
            throw new IllegalStateException("Annonce déjà modérée.");
        annonces.moderer(a.getIdAnnonce(), accepter ? StatutAnnonce.ACTIVE : StatutAnnonce.REFUSEE, admin.getIdUtilisateur());
    }
}