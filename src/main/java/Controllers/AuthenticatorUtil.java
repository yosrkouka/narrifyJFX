package Controllers;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;

public class AuthenticatorUtil {
    private static final GoogleAuthenticator gAuth = new GoogleAuthenticator();
    private static String secret;

    public static String generateSecretKey() {
        GoogleAuthenticatorKey key = gAuth.createCredentials();
        secret = key.getKey();
        return secret;
    }

    public static boolean verifyCode(int code) {
        return gAuth.authorize(secret, code);
    }

    public static String getSecret() {
        return secret;
    }
}