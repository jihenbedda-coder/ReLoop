package Models;

import java.util.ArrayList;

public class CentreRecyclage extends Partenaire implements Traitable {

    private double capaciteTraitement; // en kg
    private String horaires;

    private final ArrayList<Traitement> traitements = new ArrayList<>();

    public CentreRecyclage(int idUtilisateur, String nom, String prenom, String email,
                           String motDePasse, String telephone, Adresse adresse,
                           String nomOrganisation, Adresse adresseOrganisation,
                           String domaineActivite, double capaciteTraitement,
                           String horaires) throws Exception {
        super(idUtilisateur, nom, prenom, email, motDePasse, telephone, adresse,
              nomOrganisation, adresseOrganisation, domaineActivite);
        setCapaciteTraitement(capaciteTraitement);
        this.horaires = horaires;
    }

    // CHARGEMENT depuis la base
    public CentreRecyclage(int idUtilisateur, String nom, String prenom, String email,
                           String motDePasseHash, String telephone, Adresse adresse,
                           boolean compteBloque, String nomOrganisation,
                           Adresse adresseOrganisation, String domaineActivite,
                           double capaciteTraitement, String horaires) {
        super(idUtilisateur, nom, prenom, email, motDePasseHash, telephone, adresse,
              compteBloque, nomOrganisation, adresseOrganisation, domaineActivite);
        setCapaciteTraitement(capaciteTraitement);
        this.horaires = horaires;
    }

    // Recyclable = ne peut plus être réutilisé
    @Override
    public boolean verifierObjet(Objet o) {
        return o != null && !o.verifierReutilisation();
    }

    public void accepterObjet(Objet o) {
        if (!verifierObjet(o)) {
            throw new IllegalArgumentException("Cet objet n'est pas recyclable.");
        }
        if (!o.isDisponible()) {
            throw new IllegalStateException("Cet objet n'est pas disponible.");
        }
        if (calculerChargeEnCours() + o.getPoids() > capaciteTraitement) {
            throw new IllegalStateException("Capacité de traitement dépassée.");
        }
        Traitement traitement = new Traitement(o, this);
        traitement.setStatut(StatutTraitement.ACCEPTE);
        traitements.add(traitement);
        o.setDisponible(false);
    }

    public void recyclerObjet(Objet o) {
        Traitement traitement = trouverTraitement(o);
        if (traitement == null || traitement.getStatut() != StatutTraitement.ACCEPTE) {
            throw new IllegalStateException("Cet objet doit d'abord être accepté.");
        }
        traitement.setStatut(StatutTraitement.RECYCLE);
    }

    // Recycle l'objet seulement s'il a été vérifié et accepté
    // (accepterObjet fait la vérification avant d'accepter)
    @Override
    public void traiterObjet(Objet o) {
        Traitement traitement = trouverTraitement(o);
        if (traitement != null && traitement.getStatut() == StatutTraitement.ACCEPTE) {
            recyclerObjet(o);
        }
    }

    private Traitement trouverTraitement(Objet o) {
        for (Traitement t : traitements) {
            if (t.getObjet().equals(o)) {
                return t;
            }
        }
        return null;
    }

    // Poids total des objets acceptés mais pas encore recyclés
    private double calculerChargeEnCours() {
        double total = 0;
        for (Traitement t : traitements) {
            if (t.getStatut() != StatutTraitement.RECYCLE) {
                total += t.getQuantiteKg();
            }
        }
        return total;
    }

    public double getCapaciteTraitement() {
        return capaciteTraitement;
    }

    public void setCapaciteTraitement(double capaciteTraitement) {
        if (capaciteTraitement < 0) {
            throw new IllegalArgumentException("La capacité doit être positive.");
        }
        this.capaciteTraitement = capaciteTraitement;
    }

    public String getHoraires() {
        return horaires;
    }

    public void setHoraires(String horaires) {
        this.horaires = horaires;
    }
}
