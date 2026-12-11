package Models;

public class Adresse { 
	private String rue;
	private  String codePost;
	private String ville;
	private String pays;
	public String getRue() {
		return rue;
	}
	
	public String getCodePost() {
		return codePost;
	}
	
	public String getVille() {
		return ville;
	}
	
	public String getPays() {
		return pays;
	}
	public Adresse() {
    }
	
	public Adresse(String rue, String codePost, String ville, String pays) {
		super();
		this.rue = rue;
		this.codePost = codePost;
		this.ville = ville;
		this.pays = pays;
	}
	
	@Override
	public String toString() {
		return "Adresse [rue=" + rue + ", codePost=" + codePost + ", ville=" + ville + ", pays=" + pays + "]";
	}
	
	
	

}
