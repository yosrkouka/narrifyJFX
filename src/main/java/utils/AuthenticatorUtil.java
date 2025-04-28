package utils;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import com.warrenstrange.googleauth.GoogleAuthenticatorQRGenerator;
import models.User;
import java.security.SecureRandom;
import org.apache.commons.codec.binary.Base32;

public class AuthenticatorUtil {
    private static final GoogleAuthenticator gAuth = new GoogleAuthenticator();
    private static final SecureRandom secureRandom = new SecureRandom();
    private static final Base32 base32 = new Base32();

    public static String generateSecretKey() {
        // Generate 20 bytes (160 bits) which is the recommended length for Google Authenticator
        byte[] buffer = new byte[20];
        secureRandom.nextBytes(buffer);

        // Encode in Base32 and remove padding
        String secretKey = base32.encodeToString(buffer).replace("=", "");
        System.out.println("Generated new secret key: " + secretKey);
        return secretKey;
    }

    public static boolean verifyCode(int code) {
        User currentUser = utils.Session.getCurrentUser();
        if (currentUser == null || currentUser.getSecretKey() == null) {
            System.err.println("No current user or secret key is null");
            return false;
        }
        return verifyCode(code, currentUser.getSecretKey());
    }

    public static boolean verifyCode(int code, String secretKey) {
        if (secretKey == null || secretKey.isEmpty()) {
            System.err.println("Secret key is null or empty");
            return false;
        }

        try {
            System.out.println("Verifying code: " + code);
            System.out.println("Using secret key: " + secretKey);

            // Add padding back if needed
            String paddedSecret = secretKey;
            int paddingLength = 8 - (secretKey.length() % 8);
            if (paddingLength != 8) {
                paddedSecret = secretKey + "=".repeat(paddingLength);
            }

            boolean isValid = gAuth.authorize(paddedSecret, code);
            System.out.println("Verification result: " + isValid);
            return isValid;
        } catch (Exception e) {
            System.err.println("Error verifying code: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}