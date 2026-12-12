package Models;

public abstract class Utilisateur {
	 protected int idUtilisateur;
	    protected String nom;
	    protected String prenom;
	    protected String email;
	    protected String motDePasseHash;
	    protected String telephone;
	    protected Adresse adresse;
	    protected boolean compteBloque;
		public String getNom() {
			return nom;
		}
		public void setNom(String nom) {
			this.nom = nom;
		}
		public String getPrenom() {
			return prenom;
		}
		public void setPrenom(String prenom) {
			this.prenom = prenom;
		}
		public String getEmail() {
			return email;
		}
		public void setEmail(String email) {
			this.email = email;
		}
		public String getMotDePasse() {
			return motDePasseHash;
		}
		public void setMotDePasse(String motDePasseHash) 
		{ this.motDePasseHash = motDePasseHash; }
		
		public String getTelephone() {
			return telephone;
		}
		public void setTelephone(String telephone) {
			this.telephone = telephone;
		}
		public Adresse getAdresse() {
			return adresse;
		}
		public void setAdresse(Adresse adresse) {
			this.adresse = adresse;
		}
		public int getIdUtilisateur() {
			return idUtilisateur;
		}
		
		public boolean isCompteBloque() {
			return compteBloque;
		}
		public void setCompteBloque(boolean compteBloque) {
			this.compteBloque = compteBloque;
		}
		public Utilisateur(int idUtilisateur, String nom, String prenom, String email, String motDePasse, String telephone,
				Adresse adresse)  throws Exception {
			
			this.idUtilisateur = idUtilisateur;
			this.nom = nom;
			this.prenom = prenom;
			this.email = email;
			this.motDePasseHash = PasswordUtil.hacher(motDePasse);
			this.telephone = telephone;
			this.adresse = adresse;
			this.compteBloque=false;
		}
		 // Constructeur 2 : CHARGEMENT depuis la base (le hash est déjà haché, on ne le re-hache pas)
	    public Utilisateur(int idUtilisateur, String nom, String prenom, String email,
	                       String motDePasseHash, String telephone, Adresse adresse,
	                       boolean compteBloque) {
	        this.idUtilisateur = idUtilisateur;
	        this.nom = nom;
	        this.prenom = prenom;
	        this.email = email;
	        this.motDePasseHash = motDePasseHash;
	        this.telephone = telephone;
	        this.adresse = adresse;
	        this.compteBloque = compteBloque;
	    }
		public void bloquer() {
			compteBloque=true;
		}
		public void debloquer() {
			compteBloque=false;
		}
		
	    public boolean seConnecter(String email,String motDePasse) 
	    	throws Exception {

	    	    return !compteBloque
	    	            && this.email.equals(email)
	    	            && PasswordUtil.verifier(
	    	                motDePasse,
	    	                this.motDePasseHash
	    	            );
	    	
	}
	    public void seDeconnecter() {
	        System.out.println("Déconnexion réussie !");
	    }
	    
	    
	    public boolean modifierMotDePasse(String ancien,String nouveau) throws Exception{
	    	  if(PasswordUtil.verifier(ancien, motDePasseHash)) {
	    		  motDePasseHash=PasswordUtil.hacher(nouveau);
	    		  return true;
	    	  }
	    	  return false;
	    	
	    }
}
    

