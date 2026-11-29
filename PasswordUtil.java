import java.security.MessageDigest;
import java.security.SecureRandom;

public class PasswordUtil {

    public static String newSalt() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[16];
        random.nextBytes(bytes);
        return toHex(bytes);
    }


    public static String hash(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] result = digest.digest((salt + password).getBytes("UTF-8"));
            return toHex(result);
        } catch (Exception e) {

            System.out.println("Error: the password could not be secured.");
            System.exit(1);
            return "";
        }
    }

    

    public static boolean matches(String password, String salt, String savedHash) {
        String newHash = hash(password, salt);
       
        return MessageDigest.isEqual(newHash.getBytes(), savedHash.getBytes());
    }

    
    public static String toHex(byte[] bytes) {
        String hex = "";
        for (int i = 0; i < bytes.length; i++) {
            String h = Integer.toHexString(bytes[i] & 0xff);
            if (h.length() == 1)
                h = "0" + h;
            hex += h;
        }
        return hex;
    }
}
