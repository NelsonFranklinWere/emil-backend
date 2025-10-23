import java.security.KeyGenerator;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKey;

public class GenerateEncryptionKey {
    public static void main(String[] args) {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(256, new SecureRandom());
            SecretKey secretKey = keyGenerator.generateKey();
            String base64Key = Base64.getEncoder().encodeToString(secretKey.getEncoded());
            System.out.println("Generated 256-bit AES encryption key:");
            System.out.println(base64Key);
            System.out.println("\nAdd this to your application.properties:");
            System.out.println("app.encryption.key=" + base64Key);
        } catch (Exception e) {
            System.err.println("Error generating key: " + e.getMessage());
        }
    }
}