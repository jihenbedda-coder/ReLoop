package Models;
	import java.security.SecureRandom;
	import java.security.MessageDigest;
	import java.security.spec.KeySpec;
	import javax.crypto.SecretKeyFactory;
	import javax.crypto.spec.PBEKeySpec;
	import java.util.Base64;


	public class PasswordUtil { 
		private static final int ITERATIONS= 210000;
	    private static final int KEY_LENGTH = 256;

	    // Générer le hash
	    public static String hacher(String motDePasse)
	            throws Exception {

	        byte[] sel = new byte[16];

	        SecureRandom random = new SecureRandom();
	        random.nextBytes(sel);

	        KeySpec spec = new PBEKeySpec(
	            motDePasse.toCharArray(),
	            sel,
	            ITERATIONS,
	            KEY_LENGTH
	        );

	        SecretKeyFactory factory =
	            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

	        byte[] hash = factory.generateSecret(spec).getEncoded();

	        return Base64.getEncoder().encodeToString(sel)
	                + ":"
	                + Base64.getEncoder().encodeToString(hash);
	    }

	    // Vérifier le mot de passe
	    public static boolean verifier(
	            String motDePasse,
	            String hashStocke) throws Exception {

	        String[] parties = hashStocke.split(":");

	        byte[] sel = Base64.getDecoder().decode(parties[0]);
	        byte[] hashOriginal =
	            Base64.getDecoder().decode(parties[1]);

	        KeySpec spec = new PBEKeySpec(
	            motDePasse.toCharArray(),
	            sel,
	            ITERATIONS,
	            KEY_LENGTH
	            
	        );

	        SecretKeyFactory factory =
	            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

	        byte[] nouveauHash = factory.generateSecret(spec).getEncoded();

	        return MessageDigest.isEqual(hashOriginal, nouveauHash);
	    }
	}


}
