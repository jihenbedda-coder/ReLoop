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

    /** Toutes les annonces du citoyen, quel que soit leur statut. */
    public List<Annonce> mesAnnonces(Citoyen c) throws Exception {
        return annonces.listerParCitoyen(c.getIdUtilisateur());
    }

    /** Le citoyen supprime son annonce : elle disparaît chez l'admin, les partenaires et les autres citoyens. */
    public void annuler(Citoyen c, Annonce a) throws Exception {
        Annonce fraiche = annonces.trouverParId(a.getIdAnnonce());
        if (fraiche == null || fraiche.getCitoyen() == null
                || fraiche.getCitoyen().getIdUtilisateur() != c.getIdUtilisateur())
            throw new SecurityException("Ce n'est pas votre annonce.");
        StatutAnnonce s = fraiche.consulterStatut();
        if (s != StatutAnnonce.EN_ATTENTE && s != StatutAnnonce.ACTIVE)
            throw new IllegalStateException("Cette annonce ne peut plus être supprimée.");
        if (!fraiche.getObjet().isDisponible())
            throw new IllegalStateException("Cet objet est déjà pris en charge, impossible de supprimer.");
        int id = fraiche.getIdAnnonce();
        Tx.run(x -> {
            Tx.update(x, "UPDATE annonces SET statut='ANNULEE' WHERE id_annonce=?", id);
            // les demandes en attente sur cette annonce sont annulées aussi
            Tx.update(x, "UPDATE demandes SET statut='ANNULEE' WHERE id_annonce=? AND statut='EN_ATTENTE'", id);
            return null;
        });
    }

    /** Historique de l'association : dons acceptés ou refusés par elle. */
    public List<Annonce> historiqueDons(Association a) throws Exception {
        return annonces.listerTraiteesPar(a.getIdUtilisateur(), TypeOffre.DON);
    }

    /** Historique du centre : annonces de recyclage acceptées ou refusées par lui. */
    public List<Annonce> historiqueRecyclage(CentreRecyclage c) throws Exception {
        return annonces.listerTraiteesPar(c.getIdUtilisateur(), TypeOffre.RECYCLAGE);
    }

    public List<Annonce> actives() throws Exception { return annonces.listerAnnoncesActives(); }
    public List<Annonce> enAttente() throws Exception { return annonces.listerParStatut(StatutAnnonce.EN_ATTENTE); }

    /** Ce que voit un citoyen : jamais les dons ni le recyclage, ni ses propres annonces. */
    public List<Annonce> pourCitoyens(Citoyen c) throws Exception {
        return annonces.listerAnnoncesActives().stream()
                .filter(a -> a.getTypeOffre() == TypeOffre.REPARATION
                        || a.getTypeOffre() == TypeOffre.RECUPERATION)
                .filter(a -> a.getCitoyen() == null
                        || a.getCitoyen().getIdUtilisateur() != c.getIdUtilisateur())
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
                .filter(a -> a.getTypeOffre() == TypeOffre.RECYCLAGE && a.getObjet().isDisponible())
                .toList();
    }

    public void moderer(Utilisateur admin, Annonce a, boolean accepter) throws Exception {
        if (!(admin instanceof Administrateur)) throw new SecurityException("Réservé à l'administrateur.");
        if (annonces.trouverParId(a.getIdAnnonce()).consulterStatut() != StatutAnnonce.EN_ATTENTE)
            throw new IllegalStateException("Annonce déjà modérée.");
        annonces.moderer(a.getIdAnnonce(), accepter ? StatutAnnonce.ACTIVE : StatutAnnonce.REFUSEE, admin.getIdUtilisateur());
    }
}