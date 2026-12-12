package Models;

public class Adresse { 
	
	private String rue;
	private  String codePostal;
	private String ville;
	private String pays;
	public String getRue() {
		return rue;
	}
	
	public String getCodePostal() {
		return codePostal;
	}
	
	public String getVille() {
		return ville;
	}
	
	public String getPays() {
		return pays;
	}
	public Adresse() {
    }
	
	public Adresse(String rue, String codePostal, String ville, String pays) {
		super();
		this.rue = rue;
		this.codePostal = codePostal;
		this.ville = ville;
		this.pays = pays;
	}
	
	@Override
	public String toString() {
		return "Adresse [rue=" + rue + ", codePostal=" + codePostal + ", ville=" + ville + ", pays=" + pays + "]";
	}
	
	

}
