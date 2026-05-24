package Dannise;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * PasswordUtil — utility class for hashing passwords with SHA-256.
 *
 * NOTE: For production systems with very high security requirements,
 * consider BCrypt (requires bcrypt library, e.g. org.mindrot:jbcrypt).
 * SHA-256 is a strong, standard-library option for academic/coursework use.
 *
 * Migration tip: when updating existing users, hash on next successful
 * plain-text login, then store the hash going forward.
 */
public class PasswordUtil {

    private PasswordUtil() {}   // utility class — no instantiation

    /**
     * Returns the lowercase hex SHA-256 digest of the given plain-text
     * password, or throws RuntimeException if the algorithm is unavailable
     * (which cannot happen on any standard JVM).
     */
    public static String hash(String plainText) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(plainText.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is required by the Java SE spec — this block is unreachable
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    /**
     * Convenience method: compares a plain-text attempt against a stored hash.
     * Both arguments must be non-null.
     */
    public static boolean verify(String plainText, String storedHash) {
        return hash(plainText).equals(storedHash);
    }
}