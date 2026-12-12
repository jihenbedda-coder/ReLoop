package Models;

import java.time.LocalDate;
import java.util.ArrayList;

public class Association extends Partenaire implements Traitable {

    private String domaineSocial;
    private int nombreBeneficiaires;

    // Association (0..*) -- Objet (0..*), avec la classe-association Don
    private final ArrayList<Don> dons = new ArrayList<>();

    public Association(int idUtilisateur, String nom, String prenom, String email,
                       String motDePasse, String telephone, Adresse adresse,
                       String nomOrganisation, Adresse adresseOrganisation,
                       String domaineActivite, String domaineSocial,
                       int nombreBeneficiaires) throws Exception {
        super(idUtilisateur, nom, prenom, email, motDePasse, telephone, adresse,
              nomOrganisation, adresseOrganisation, domaineActivite);
        this.domaineSocial = domaineSocial;
        setNombreBeneficiaires(nombreBeneficiaires);
    }

    @Override
    public boolean verifierObjet(Objet o) {
        return o != null && o.isDisponible() && o.verifierReutilisation();
    }

    @Override
    public void traiterObjet(Objet o) {
        recevoirDon(o);
    }

    public void recevoirDon(Objet o) {
        recevoirDon(o, null); // donateur inconnu (0..1)
    }

    public void recevoirDon(Objet o, Citoyen donateur) {
        if (!verifierObjet(o)) {
            throw new IllegalArgumentException("Cet objet ne peut pas être reçu en don.");
        }
        dons.add(new Don());
        o.setDisponible(false);
    }

    public void organiserCollecte() {
        System.out.println("Collecte organisée par " + nomOrganisation
                + " (" + domaineSocial + ").");
    }

    public ArrayList<Objet> consulterDons() {
        ArrayList<Objet> objets = new ArrayList<>();
        for (Don don : dons) {
            //objets.add(don.getObjet());
        }
        return objets;
    }

    public String getDomaineSocial() {
        return domaineSocial;
    }

    public void setDomaineSocial(String domaineSocial) {
        this.domaineSocial = domaineSocial;
    }

    public int getNombreBeneficiaires() {
        return nombreBeneficiaires;
    }

    public void setNombreBeneficiaires(int nombreBeneficiaires) {
        if (nombreBeneficiaires < 0) {
            throw new IllegalArgumentException("Le nombre de bénéficiaires doit être positif.");
        }
        this.nombreBeneficiaires = nombreBeneficiaires;
    }
}