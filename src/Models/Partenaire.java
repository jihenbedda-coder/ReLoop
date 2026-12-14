package Models;

import java.util.ArrayList;

public abstract class Partenaire extends Utilisateur {

    protected String nomOrganisation;
    protected String adresseOrganisation;
    protected String domaineActivite;

    private final ArrayList<Demande> demandes = new ArrayList<>();

    public Partenaire(int idUtilisateur, String nom, String prenom, String email,
                      String motDePasse, String telephone, String adresse,
                      String nomOrganisation, String adresseOrganisation,
                      String domaineActivite) throws Exception {
        super(idUtilisateur, nom, prenom, email, motDePasse, telephone, adresse);
        this.nomOrganisation = nomOrganisation;
        this.adresseOrganisation = adresseOrganisation;
        this.domaineActivite = domaineActivite;
    }

    // CHARGEMENT depuis la base
    public Partenaire(int idUtilisateur, String nom, String prenom, String email,
                      String motDePasseHash, String telephone, String adresse,
                      boolean compteBloque, String nomOrganisation,
                      String adresseOrganisation, String domaineActivite) {
        super(idUtilisateur, nom, prenom, email, motDePasseHash, telephone, adresse, compteBloque);
        this.nomOrganisation = nomOrganisation;
        this.adresseOrganisation = adresseOrganisation;
        this.domaineActivite = domaineActivite;
    }

    public ArrayList<Demande> consulterDemandes() {
        return new ArrayList<>(demandes); // copie : protège la liste interne
    }

    public void ajouterDemande(Demande demande) {
        if (demande != null && !demandes.contains(demande)) {
            demande.setPartenaire(this);
            demandes.add(demande);
        }
    }

    public String getNomOrganisation() {
        return nomOrganisation;
    }

    public void setNomOrganisation(String nomOrganisation) {
        this.nomOrganisation = nomOrganisation;
    }

    public String getAdresseOrganisation() {
        return adresseOrganisation;
    }

    public void setAdresseOrganisation(String adresseOrganisation) {
        this.adresseOrganisation = adresseOrganisation;
    }

    public String getDomaineActivite() {
        return domaineActivite;
    }

    public void setDomaineActivite(String domaineActivite) {
        this.domaineActivite = domaineActivite;
    }
}

