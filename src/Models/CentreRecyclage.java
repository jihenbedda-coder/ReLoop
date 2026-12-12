package Models;

import java.time.LocalDate;
import java.util.ArrayList;

public class CentreRecyclage extends Partenaire implements Traitable {

    private double capaciteTraitement; // en kg
    private String horaires;

    // CentreRecyclage (0..*) -- Objet (0..*), avec la classe-association Traitement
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

    @Override
    public boolean verifierObjet(Objet o) {
        return o != null
                && o.isDisponible()
                && calculerChargeEnCours() + o.getPoids() <= capaciteTraitement;
    }

    public void accepterObjet(Objet o) {
        if (!verifierObjet(o)) {
            throw new IllegalArgumentException("Cet objet ne peut pas être accepté.");
        }
        Traitement traitement = new Traitement(o, LocalDate.now(), o.getPoids());
        traitement.setStatut(StatutTraitement.ACCEPTE);
        traitements.add(traitement);
        o.setDisponible(false);
    }

    public void recyclerObjet(Objet o) {
        Traitement traitement = trouverTraitement(o);
        if (traitement == null || traitement.getStatut() != StatutTraitement.ACCEPTE) {
            throw new IllegalStateException("L'objet doit d'abord être accepté.");
        }
        traitement.setStatut(StatutTraitement.RECYCLE);
    }

    // Traitement complet : acceptation (si nécessaire) puis recyclage
    @Override
    public void traiterObjet(Objet o) {
        if (trouverTraitement(o) == null) {
            accepterObjet(o);
        }
        recyclerObjet(o);
    }

    private Traitement trouverTraitement(Objet o) {
        for (Traitement t : traitements) {
            if (t.getIdObjet() == o) {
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
