package util;

import util.PasswordUtil;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Secure password hashing using BCrypt.
 *
 * Maven dependency to add in pom.xml:
 * <dependency>
 * <groupId>org.mindrot</groupId>
 * <artifactId>jbcrypt</artifactId>
 * <version>0.4</version>
 * </dependency>
 *
 * OR download jbcrypt-0.4.jar and add to your lib/ folder.
 */
public class PasswordUtil {

    private static final int SALT_ROUNDS = 12;

    /** Hash a plain-text password. Call this on signup. */
    public static String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(SALT_ROUNDS));
    }

    /** Verify a plain-text password against a stored hash. Call this on login. */
    public static boolean verify(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null)
            return false;
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Temporary backward-compat check.
     * During migration, some old passwords may still be plain text.
     * Remove this after all users have re-signed-up or been migrated.
     */
    public static boolean verifyLegacy(String plain, String stored) {
        if (stored != null && stored.startsWith("$2a$")) {
            return verify(plain, stored);
        }
        return plain.equals(stored); // old plain-text fallback
    }
}